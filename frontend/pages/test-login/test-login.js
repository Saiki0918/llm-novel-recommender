// test-login.js
Page({
  data: {
    isLogin: false,
    userInfo: {},
    token: ''
  },

  onLoad() {
    this.checkLoginStatus();
  },

  onShow() {
    this.checkLoginStatus();
  },

  // 检查登录状态
  checkLoginStatus() {
    const app = getApp();
    const localUserInfo = wx.getStorageSync('userInfo');
    const localToken = wx.getStorageSync('token');
    
    this.setData({
      isLogin: app.globalData.isLogin,
      userInfo: app.globalData.userInfo || localUserInfo || {},
      token: app.globalData.token || localToken || ''
    });
  },

  // 微信登录
  handleWechatLogin(e) {
    const { userInfo } = e.detail;
    
    if (!userInfo) {
      wx.showToast({
        title: '登录已取消',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({
      title: '登录中...'
    });

    // 模拟微信登录流程
    wx.login({
      success: (loginRes) => {
        if (loginRes.code) {
          const app = getApp();
          app.request('/api/auth/wechat-login', 'POST', {
            code: loginRes.code,
            userInfo: userInfo
          })
          .then(res => {
            wx.hideLoading();
            
            if (res.token && res.user) {
              // 保存登录状态
              wx.setStorageSync('userInfo', res.user);
              wx.setStorageSync('token', res.token);
              
              // 更新全局数据
              app.globalData.userInfo = res.user;
              app.globalData.isLogin = true;
              app.globalData.token = res.token;
              
              this.checkLoginStatus();
              
              wx.showToast({
                title: '登录成功',
                icon: 'success'
              });
              
              // 返回上一页
              setTimeout(() => {
                wx.navigateBack();
              }, 1500);
            } else {
              wx.showToast({
                title: '登录失败：缺少token或用户信息',
                icon: 'none'
              });
            }
          })
          .catch(err => {
            wx.hideLoading();
            wx.showToast({
              title: '登录失败：' + (err || '未知错误'),
              icon: 'none'
            });
          });
        } else {
          wx.hideLoading();
          wx.showToast({
            title: '获取登录凭证失败',
            icon: 'none'
          });
        }
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({
          title: '微信登录失败',
          icon: 'none'
        });
      }
    });
  },

  // 测试用户快速登录
  testLogin(e) {
    // 打印dataset信息，查看实际的属性名
    console.log('dataset信息:', e.currentTarget.dataset);
    // 获取wechatId参数
    const wechatId = e.currentTarget.dataset.wechatId;
    
    wx.showLoading({
      title: '登录中...'
    });

    const app = getApp();
    app.request('/api/auth/wechat-login', 'POST', {
      code: 'test_code_' + wechatId,
      userInfo: {
        avatarUrl: 'https://via.placeholder.com/100'
      }
    })
    .then(res => {
      wx.hideLoading();
      
      console.log('API返回的完整响应:', res);
      console.log('API返回的用户信息:', res.user);
      
      if (res.token && res.user) {
        // 为测试用户1设置固定的用户ID（102）
        if (wechatId === 'test_wechat_001') {
          res.user.id = 102;
          console.log('设置测试用户1的ID为102');
          // 不再强制设置nickName，使用数据库中的实际值
        }
        // 为测试用户2设置固定的用户ID（101）
        if (wechatId === 'test_wechat_002') {
          res.user.id = 101;
          console.log('设置测试用户2的ID为101');
          // 不再强制设置nickName，使用数据库中的实际值
        }
        console.log('修改后的用户信息:', res.user);
        // 保存登录状态
        wx.setStorageSync('userInfo', res.user);
        wx.setStorageSync('token', res.token);
        
        // 更新全局数据
        app.globalData.userInfo = res.user;
        app.globalData.isLogin = true;
        app.globalData.token = res.token;
        
        this.checkLoginStatus();
        
        wx.showToast({
          title: '测试登录成功',
          icon: 'success'
        });
        
        // 返回上一页
        setTimeout(() => {
          wx.navigateBack();
        }, 1500);
      } else {
        wx.showToast({
          title: '登录失败：API返回数据异常',
          icon: 'none'
        });
      }
    })
    .catch(err => {
      wx.hideLoading();
      wx.showToast({
        title: '登录失败：' + (err || '未知错误'),
        icon: 'none'
      });
    });
  },

  // 清除登录状态
  clearLogin() {
    wx.removeStorageSync('userInfo');
    wx.removeStorageSync('token');
    
    const app = getApp();
    app.globalData.userInfo = null;
    app.globalData.isLogin = false;
    app.globalData.token = '';
    
    this.checkLoginStatus();
    
    wx.showToast({
      title: '登录状态已清除',
      icon: 'success'
    });
  }
})