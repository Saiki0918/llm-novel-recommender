// request.js - 网络请求工具
const app = getApp();

/**
 * 处理封面图片路径，将相对路径转换为完整的URL
 * @param {string} coverPath 封面图片路径
 * @returns {string} 完整的封面图片URL
 */
const formatCoverUrl = (coverPath) => {
  if (!coverPath) return '';
  
  // 将反斜杠转换为正斜杠
  const normalizedPath = coverPath.replace(/\\/g, '/');
  
  // 如果已经是完整的URL，直接返回
  if (normalizedPath.startsWith('http://') || normalizedPath.startsWith('https://')) {
    return normalizedPath;
  }
  
  // 提取文件名
  const fileName = normalizedPath.replace(/^.*\//, '');
  
  // 从app.globalData获取baseUrl
  const baseUrl = app.globalData.baseUrl;
  
  // 返回完整的URL
  return `${baseUrl}/covers/${fileName}`;
};

/**
 * 封装微信小程序的wx.request方法
 * @param {string} url 请求地址
 * @param {string} method 请求方法 GET/POST/PUT/DELETE
 * @param {object} data 请求数据
 * @param {object} header 请求头
 * @param {boolean} showLoading 是否显示加载提示
 * @returns {Promise} 返回Promise对象
 */
const request = (url, method = 'GET', data = {}, header = {}, showLoading = true) => {
  return new Promise((resolve, reject) => {
    // 显示加载提示
    if (showLoading) {
      wx.showLoading({
        title: '加载中...',
        mask: true
      });
    }

    // 获取token
    const token = wx.getStorageSync('token') || app.globalData.token;
    if (token) {
      header['Authorization'] = `Bearer ${token}`;
    }

    // 发送请求
    wx.request({
      url: `${app.globalData.baseUrl}${url}`,
      method: method,
      data: data,
      header: {
        'content-type': 'application/json',
        ...header
      },
      timeout: 300000,  // 超时时间5分钟
      success: (res) => {
        // 隐藏加载提示
        if (showLoading) {
          wx.hideLoading();
        }

        // 处理响应结果
        if (res.statusCode === 200) {
          // 如果返回的是数组，处理每个元素的封面路径
          if (Array.isArray(res.data)) {
            res.data = res.data.map(item => {
              if (item.coverImage) {
                item.coverImage = formatCoverUrl(item.coverImage);
              }
              return item;
            });
          }
          resolve(res.data);
        } else if (res.statusCode === 204) {
          // 204 No Content - 请求成功但没有返回内容
          resolve(null);
        } else if (res.statusCode === 401) {
          // 登录过期，清除本地存储和全局数据
          wx.removeStorageSync('userInfo');
          wx.removeStorageSync('token');
          app.globalData.userInfo = null;
          app.globalData.isLogin = false;
          app.globalData.token = '';
          
          // 显示登录过期提示
          wx.showToast({
            title: '登录已过期，请重新登录',
            icon: 'none',
            duration: 2000
          });
          
          // 跳转到登录页
          wx.navigateTo({
            url: '/pages/login/login'
          });
          
          reject(new Error('登录已过期'));
        } else {
          // 其他错误
          const errorMsg = res.data.message || '请求失败';
          wx.showToast({
            title: errorMsg,
            icon: 'none',
            duration: 2000
          });
          reject(new Error(errorMsg));
        }
      },
      fail: (err) => {
        // 隐藏加载提示
        if (showLoading) {
          wx.hideLoading();
        }

        // 网络错误处理
        wx.showToast({
          title: '网络连接失败',
          icon: 'none',
          duration: 2000
        });
        reject(err);
      }
    });
  });
};

/**
 * GET请求
 * @param {string} url 请求地址
 * @param {object} data 请求数据
 * @param {object} header 请求头
 * @param {boolean} showLoading 是否显示加载提示
 * @returns {Promise} 返回Promise对象
 */
const get = (url, data = {}, header = {}, showLoading = true) => {
  return request(url, 'GET', data, header, showLoading);
};

/**
 * POST请求
 * @param {string} url 请求地址
 * @param {object} data 请求数据
 * @param {object} header 请求头
 * @param {boolean} showLoading 是否显示加载提示
 * @returns {Promise} 返回Promise对象
 */
const post = (url, data = {}, header = {}, showLoading = true) => {
  return request(url, 'POST', data, header, showLoading);
};

/**
 * PUT请求
 * @param {string} url 请求地址
 * @param {object} data 请求数据
 * @param {object} header 请求头
 * @param {boolean} showLoading 是否显示加载提示
 * @returns {Promise} 返回Promise对象
 */
const put = (url, data = {}, header = {}, showLoading = true) => {
  return request(url, 'PUT', data, header, showLoading);
};

/**
 * DELETE请求
 * @param {string} url 请求地址
 * @param {object} data 请求数据
 * @param {object} header 请求头
 * @param {boolean} showLoading 是否显示加载提示
 * @returns {Promise} 返回Promise对象
 */
const del = (url, data = {}, header = {}, showLoading = true) => {
  return request(url, 'DELETE', data, header, showLoading);
};

module.exports = {
  request,
  get,
  post,
  put,
  del
};