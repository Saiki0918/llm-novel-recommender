// login.js
Page({
  data: {
    // 微信登录不需要表单数据
  },

  onLoad() {
    // 页面加载时的逻辑
  },

  // 微信登录处理
  handleWechatLogin(e) {
    // 检查本地存储中是否已有用户信息
    const existingUserInfo = wx.getStorageSync('userInfo');
    
    // 模拟微信登录 - 优先使用已存在的用户信息
    const userData = {
      id: 102,
      username: existingUserInfo?.username || '测试用户_test_wechat_001',
      nickName: existingUserInfo?.nickName || existingUserInfo?.nickname || '微信用户',
      nickname: existingUserInfo?.nickName || existingUserInfo?.nickname || '微信用户', // 同时保存小写版本
      avatar: existingUserInfo?.avatar || '/images/avatar-default.png',
      loginType: 'wechat',
      openid: existingUserInfo?.openid || 'wechat_' + Date.now(),
      token: 'wechat-token-654321'
    };
    
    // 保存到本地存储
    wx.setStorageSync('userInfo', userData);
    wx.setStorageSync('token', userData.token);
    
    // 更新全局数据
      const app = getApp();
      app.globalData.userInfo = userData;
      app.globalData.isLogin = true;
    
    wx.showToast({
      title: '微信登录成功',
      icon: 'success',
      duration: 1500
    });
    
    // 登录成功后返回上一页或首页
    setTimeout(() => {
      wx.navigateBack({
        delta: 1
      });
    }, 1500);
  },

  // 跳转到注册页面
  goToRegister() {
    wx.navigateTo({
      url: '/pages/register/register'
    });
  },

  // 跳转到忘记密码页面
  goToForgotPassword() {
    wx.navigateTo({
      url: '/pages/forgotPassword/forgotPassword'
    });
  }
})