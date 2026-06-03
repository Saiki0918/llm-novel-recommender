// app.js
App({
  globalData: {
    userInfo: null,
    isLogin: false,
    // 优先级：本地存储 > localhost > 固定IP
    baseUrl: 'http://localhost:8080',
    token: ''
  },

  onLaunch() {
    // 初始化云开发环境
    // wx.cloud.init({
    //   env: 'your-cloud-env-id',
    //   traceUser: true
    // })

    // 从本地存储读取后端地址，如果没有则使用默认值
    const savedBaseUrl = wx.getStorageSync('baseUrl');
    if (savedBaseUrl) {
      this.globalData.baseUrl = savedBaseUrl;
      console.log('使用保存的后端地址:', savedBaseUrl);
    } else {
      // 首次使用，先尝试 localhost
      this.globalData.baseUrl = 'http://localhost:8080';
      console.log('使用默认后端地址 (localhost):', this.globalData.baseUrl);
    }

    // 检查本地存储的登录状态
    const userInfo = wx.getStorageSync('userInfo')
    const token = wx.getStorageSync('token')
    if (userInfo && token) {
      this.globalData.userInfo = userInfo
      this.globalData.isLogin = true
      this.globalData.token = token
    }

    // 监听网络状态变化
    wx.onNetworkStatusChange(res => {
      if (!res.isConnected) {
        wx.showToast({
          title: '网络连接已断开',
          icon: 'none',
          duration: 2000
        })
      }
    })
  },

  // 登录函数
  login() {
    return new Promise((resolve, reject) => {
      wx.login({
        success: res => {
          if (res.code) {
            // 获取用户信息
            wx.getUserProfile({
              desc: '用于完善用户资料',
              success: userProfileRes => {
                // 发送 code 和 userInfo 到后台进行微信登录
                wx.request({
                  url: `${this.globalData.baseUrl}/api/auth/wechat-login`,
                  method: 'POST',
                  data: {
                    code: res.code,
                    userInfo: userProfileRes.userInfo
                  },
                  success: loginRes => {
                    if (loginRes.data.success) {
                      this.globalData.token = loginRes.data.token
                      this.globalData.isLogin = true
                      this.globalData.userInfo = loginRes.data.user || null
                      wx.setStorageSync('token', loginRes.data.token)
                      if (loginRes.data.user) {
                        wx.setStorageSync('userInfo', loginRes.data.user)
                      }
                      resolve(loginRes.data)
                    } else {
                      reject(loginRes.data.message)
                    }
                  },
                  fail: err => {
                    reject(err)
                  }
                })
              },
              fail: userInfoErr => {
                reject('获取用户信息失败：' + userInfoErr.errMsg)
              }
            })
          } else {
            reject('登录失败：' + res.errMsg)
          }
        },
        fail: err => {
          reject(err)
        }
      })
    })
  },

  // 获取用户信息
  getUserInfo() {
    return new Promise((resolve, reject) => {
      if (this.globalData.userInfo) {
        resolve(this.globalData.userInfo)
      } else {
        const localUserInfo = wx.getStorageSync('userInfo')
        if (localUserInfo) {
          this.globalData.userInfo = localUserInfo
          resolve(localUserInfo)
        } else {
          wx.getUserProfile({
            desc: '用于完善用户资料',
            success: res => {
              // 注意：这里获取的是微信小程序的用户信息，不是后端返回的用户信息
              // 真实登录时会由后端返回完整的用户信息
              this.globalData.userInfo = res.userInfo
              wx.setStorageSync('userInfo', res.userInfo)
              resolve(res.userInfo)
            },
            fail: err => {
              reject(err)
            }
          })
        }
      }
    })
  },

  // 封装网络请求
  request(url, method = 'GET', data = {}, header = {}) {
    const token = this.globalData.token
    if (token) {
      header['Authorization'] = `Bearer ${token}`
    }

    return new Promise((resolve, reject) => {
      // 构建正确的URL，使用baseUrl
        // 注意：在微信开发者工具中，需要确保已勾选"不校验合法域名"
        const fullUrl = this.globalData.baseUrl + url;
      console.log('=== 开始API请求 ===');
      console.log('请求URL:', fullUrl);
      console.log('请求方法:', method);
      console.log('请求数据:', data);
      console.log('请求头:', header);
      
      // 直接发送请求，不检查网络状态
      wx.request({
        url: fullUrl,
        method: method,
        data: data,
        header: {
          'content-type': 'application/json',
          ...header
        },
        success: res => {
          console.log('=== API响应成功 ===');
          console.log('响应状态码:', res.statusCode);
          console.log('响应数据:', res.data);
          
          if (res.statusCode === 200 || res.statusCode === 201 || res.statusCode === 204) {
            resolve(res.data)
          } else if (res.statusCode === 401) {
            // 登录过期，重新登录
            wx.removeStorageSync('userInfo')
            wx.removeStorageSync('token')
            this.globalData.userInfo = null
            this.globalData.isLogin = false
            this.globalData.token = ''
            reject('登录已过期，请重新登录')
          } else {
            reject(res.data.message || `请求失败，状态码：${res.statusCode}`)
          }
        },
        fail: err => {
          console.error('=== API请求失败 ===');
          console.error('失败原因:', err);
          console.error('错误消息:', err.errMsg);
          reject(err.errMsg || '网络请求失败')
        },
        complete: () => {
          console.log('=== API请求完成 ===');
        }
      })
    })
  }
})