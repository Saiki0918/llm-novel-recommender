// user.js
const { formatAvatarUrl } = require('../../utils/url');

Page({
  data: {
    isLogin: false,
    userInfo: {},
    favoritesCount: 0,
    ratingsCount: 0,
    showAboutModal: false,
    showFeedbackModal: false
  },

  onLoad() {
    this.checkLoginStatus();
    this.loadUserStats();
  },

  onShow() {
    // 页面显示时重新检查登录状态和加载数据
    this.checkLoginStatus();
    this.loadUserStats();
  },

  // 检查登录状态
  checkLoginStatus() {
    const app = getApp();
    // 优先从本地存储获取最新的用户信息
    const localUserInfo = wx.getStorageSync('userInfo');
    const localToken = wx.getStorageSync('token');
    
    console.log('本地存储用户信息:', localUserInfo);
    console.log('全局用户信息:', app.globalData.userInfo);
    console.log('登录状态:', app.globalData.isLogin);
    
    // 优先使用本地存储的用户信息，确保获取最新数据
    let userInfo = localUserInfo || app.globalData.userInfo || {};
    console.log('原始用户信息:', userInfo);
    
    // 处理用户头像路径
    if (userInfo) {
      const originalAvatar = userInfo.avatar || userInfo.avatarUrl || userInfo.avatar_url;
      console.log('原始头像URL:', originalAvatar);
      
      const formattedAvatar = formatAvatarUrl(originalAvatar);
      console.log('处理后头像URL:', formattedAvatar);
      
      userInfo = {
        ...userInfo,
        avatar: formattedAvatar
      };
    }
    
    console.log('最终用户信息:', userInfo);
    
    this.setData({
      isLogin: app.globalData.isLogin,
      userInfo: userInfo
    });
  },

  // 加载用户统计数据
  loadUserStats() {
    const app = getApp();
    const userId = app.globalData.userInfo?.id || 102;
    
    // 从API获取真实数据
    Promise.all([
      // 获取收藏数量
      app.request(`/api/favorites/user/${parseInt(userId)}`, 'GET').catch(() => []),
      // 获取评分数量
      app.request(`/reviews/user/${userId}`, 'GET').catch(() => [])
    ]).then(([favoritesRes, reviewsRes]) => {
      const favoritesCount = Array.isArray(favoritesRes) ? favoritesRes.length : 0;
      const ratingsCount = Array.isArray(reviewsRes) ? reviewsRes.length : 0;
      
      this.setData({
        favoritesCount,
        ratingsCount
      });
      
      // 同步到本地存储
      wx.setStorageSync('favoritesCount', favoritesCount);
      wx.setStorageSync('ratingsCount', ratingsCount);
    }).catch(() => {
      // API失败时使用本地存储
      const favoritesCount = wx.getStorageSync('favoritesCount') || 0;
      const ratingsCount = wx.getStorageSync('ratingsCount') || 0;
      this.setData({
        favoritesCount,
        ratingsCount
      });
    });
  },

  // 跳转到登录页
  goToLogin() {
    if (!this.data.isLogin) {
      wx.navigateTo({
        url: '/pages/test-login/test-login'
      });
    }
  },

  // 跳转到我的评分
  goToRatings() {
    wx.switchTab({
      url: '/pages/bookshelf/bookshelf'
    });
    // 可以在这里添加逻辑，让书架页面默认显示评分过的书标签
  },

  // 跳转到书架
  goToBookshelf() {
    wx.switchTab({
      url: '/pages/bookshelf/bookshelf'
    });
  },

  // 跳转到收藏
  goToFavorites() {
    wx.switchTab({
      url: '/pages/bookshelf/bookshelf'
    });
    // 可以在这里添加逻辑，让书架页面默认显示收藏标签
  },

  // 跳转到个人设置
  goToSettings() {
    wx.navigateTo({
      url: '/pages/settings/settings'
    });
  },

  // 跳转到关于我们
  goToAbout() {
    this.setData({
      showAboutModal: true
    });
  },

  // 关闭关于我们弹窗
  closeAboutModal() {
    this.setData({
      showAboutModal: false
    });
  },

  // 跳转到意见反馈
  goToFeedback() {
    this.setData({
      showFeedbackModal: true
    });
  },

  // 关闭意见反馈弹窗
  closeFeedbackModal() {
    this.setData({
      showFeedbackModal: false
    });
  },

  // 跳转到偏好设置
  goToPreferences() {
    wx.navigateTo({
      url: '/pages/preference/preference'
    });
  },

  // 跳转到管理员后台
  goToAdmin() {
    wx.navigateTo({
      url: '/pages/admin/admin'
    });
  },

  // 跳转到服务器设置
  goToServerSettings() {
    wx.navigateTo({
      url: '/pages/server-settings/server-settings'
    });
  },

  // 退出登录
  logout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: res => {
        if (res.confirm) {
          const app = getApp();
          // 清除本地存储和全局数据
          wx.removeStorageSync('userInfo');
          wx.removeStorageSync('token');
          app.globalData.userInfo = null;
          app.globalData.isLogin = false;
          app.globalData.token = '';
          
          // 更新页面数据
          this.setData({
            isLogin: false,
            userInfo: {}
          });
          
          wx.showToast({
            title: '已退出登录',
            icon: 'success'
          });
        }
      }
    });
  }
})