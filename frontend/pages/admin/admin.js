// admin.js
Page({
  data: {},

  onLoad() {
    // 检查是否是管理员
    this.checkAdminStatus();
  },

  // 检查管理员状态
  checkAdminStatus() {
    const app = getApp();
    const userInfo = app.globalData.userInfo || wx.getStorageSync('userInfo');
    
    if (!userInfo || !userInfo.isAdmin) {
      wx.showModal({
        title: '提示',
        content: '您没有管理员权限',
        showCancel: false,
        success: () => {
          wx.navigateBack();
        }
      });
    }
  },

  // 跳转到小说管理
  goToNovelManage() {
    wx.navigateTo({
      url: '/pages/admin-novel/admin-novel'
    });
  },

  // 跳转到用户管理
  goToUserManage() {
    wx.navigateTo({
      url: '/pages/admin-user/admin-user'
    });
  }
})