// preference.js
Page({
  data: {
    userId: null, // 从全局获取用户ID
    allTags: [
      { name: '玄幻', icon: '⚡' },
      { name: '仙侠', icon: '🏮' },
      { name: '都市', icon: '🌆' },
      { name: '历史', icon: '📜' },
      { name: '科幻', icon: '🚀' },
      { name: '游戏', icon: '🎮' },
      { name: '军事', icon: '⚔️' },
      { name: '灵异', icon: '👻' },
      { name: '二次元', icon: '🌸' },
      { name: '悬疑', icon: '🔍' }
    ],
    selectedTags: [],
    saving: false
  },

  onLoad() {
    const app = getApp();
    // 从全局获取用户ID
    if (app.globalData.userInfo && app.globalData.userInfo.id) {
      this.setData({ userId: app.globalData.userInfo.id });
    } else {
      // 从本地存储获取
      const userInfo = wx.getStorageSync('userInfo');
      if (userInfo && userInfo.id) {
        this.setData({ userId: userInfo.id });
      } else {
        // 如果没有登录，提示用户登录
        wx.showToast({
          title: '请先登录',
          icon: 'none',
          duration: 2000
        });
        // 跳转到登录页面
        setTimeout(() => {
          wx.navigateTo({ url: '/pages/login/login' });
        }, 2000);
        return;
      }
    }
    this.loadUserPreferences();
  },

  // 加载用户偏好
  loadUserPreferences() {
    const app = getApp();
    const url = `/api/preferences/user/${this.data.userId}`;
    
    app.request(url, 'GET')
      .then(res => {
        console.log('获取用户偏好:', res);
        if (res && res.preferredTags) {
          this.setData({
            selectedTags: res.preferredTags.split(',')
          });
        }
      })
      .catch(err => {
        console.error('获取用户偏好失败:', err);
        // 从本地存储获取备选
        const localTags = wx.getStorageSync('preferredTags') || [];
        if (localTags.length > 0) {
          this.setData({ selectedTags: localTags });
        }
      });
  },

  // 切换标签选择
  toggleTag(e) {
    const tag = e.currentTarget.dataset.tag;
    let selectedTags = [...this.data.selectedTags];
    
    if (selectedTags.includes(tag)) {
      // 取消选择
      selectedTags = selectedTags.filter(t => t !== tag);
    } else {
      // 添加选择
      selectedTags.push(tag);
    }
    
    this.setData({ selectedTags });
  },

  // 保存偏好设置
  savePreferences() {
    if (this.data.saving) return;
    
    this.setData({ saving: true });
    
    const app = getApp();
    const url = `/api/preferences/user/${this.data.userId}/tags`;
    // 处理空选择的情况
    const tags = this.data.selectedTags.length > 0 ? this.data.selectedTags.join(',') : '';
    
    // 保存到本地存储
    wx.setStorageSync('preferredTags', this.data.selectedTags);
    
    // 为PUT请求设置正确的content-type
    app.request(url, 'PUT', tags, { 'content-type': 'text/plain' })
      .then(res => {
        console.log('保存用户偏好成功:', res);
        wx.showToast({
          title: '保存成功',
          icon: 'success',
          duration: 2000
        });
      })
      .catch(err => {
        console.error('保存用户偏好失败:', err);
        wx.showToast({
          title: '保存失败',
          icon: 'none',
          duration: 2000
        });
      })
      .finally(() => {
        this.setData({ saving: false });
      });
  },

  // 移除已选择的标签
  removeTag(e) {
    const tag = e.currentTarget.dataset.tag;
    if (tag) {
      const selectedTags = this.data.selectedTags.filter(t => t !== tag);
      this.setData({ selectedTags });
    }
  },

  // 清空所有选择
  clearAll() {
    wx.showModal({
      title: '提示',
      content: '确定要清空所有选择的标签吗？',
      success: res => {
        if (res.confirm) {
          this.setData({ selectedTags: [] });
        }
      }
    });
  }
})