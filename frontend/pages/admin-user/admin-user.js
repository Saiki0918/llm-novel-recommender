// admin-user.js
Page({
  data: {
    users: [],
    searchKeyword: '',
    page: 0,
    size: 20,
    hasMore: true,
    loading: false,
    showModal: false,
    formData: {
      id: null,
      username: '',
      nickname: '',
      email: '',
      isAdmin: false
    }
  },

  onLoad() {
    this.checkAdminStatus();
    this.loadUsers();
  },

  onPullDownRefresh() {
    this.refresh();
  },

  onReachBottom() {
    if (this.data.hasMore) {
      this.loadMore();
    }
  },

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

  processUsers(users) {
    return users.map(user => {
      const name = user.nickname || user.username || 'U';
      return {
        ...user,
        avatarLetter: name.charAt(0).toUpperCase()
      };
    });
  },

  loadUsers(refresh = false) {
    if (this.data.loading) return;
    
    const app = getApp();
    const page = refresh ? 0 : this.data.page;
    
    this.setData({ loading: true });
    wx.showLoading({ title: '加载中...' });

    app.request(`/api/users?page=${page}&size=${this.data.size}`, 'GET')
      .then(res => {
        wx.hideLoading();
        wx.stopPullDownRefresh();
        
        if (Array.isArray(res)) {
          const processedUsers = this.processUsers(res);
          const newUsers = refresh ? processedUsers : [...this.data.users, ...processedUsers];
          this.setData({
            users: newUsers,
            page: page + 1,
            hasMore: res.length === this.data.size,
            loading: false
          });
        }
      })
      .catch(err => {
        wx.hideLoading();
        wx.stopPullDownRefresh();
        this.setData({ loading: false });
        wx.showToast({
          title: '加载失败',
          icon: 'none'
        });
      });
  },

  refresh() {
    this.setData({
      page: 0,
      hasMore: true,
      searchKeyword: ''
    });
    this.loadUsers(true);
  },

  loadMore() {
    this.loadUsers();
  },

  onSearchInput(e) {
    this.setData({
      searchKeyword: e.detail.value
    });
  },

  searchUsers() {
    if (!this.data.searchKeyword.trim()) {
      this.refresh();
      return;
    }

    const keyword = this.data.searchKeyword.toLowerCase();
    const filteredUsers = this.data.users.filter(user => 
      (user.username && user.username.toLowerCase().includes(keyword)) ||
      (user.nickname && user.nickname.toLowerCase().includes(keyword))
    );

    this.setData({
      users: filteredUsers,
      hasMore: false
    });
  },

  editUser(e) {
    const id = e.currentTarget.dataset.id;
    const user = this.data.users.find(u => u.id === id);
    
    if (user) {
      this.setData({
        showModal: true,
        formData: {
          id: user.id,
          username: user.username || '',
          nickname: user.nickname || '',
          email: user.email || '',
          isAdmin: user.isAdmin || false
        }
      });
    }
  },

  deleteUser(e) {
    const id = e.currentTarget.dataset.id;
    const app = getApp();
    
    wx.showModal({
      title: '提示',
      content: '确定要删除该用户吗？',
      success: res => {
        if (res.confirm) {
          wx.showLoading({ title: '删除中...' });
          
          app.request(`/api/users/${id}`, 'DELETE')
            .then(() => {
              wx.hideLoading();
              wx.showToast({
                title: '删除成功',
                icon: 'success'
              });
              this.refresh();
            })
            .catch(err => {
              wx.hideLoading();
              wx.showToast({
                title: '删除失败',
                icon: 'none'
              });
            });
        }
      }
    });
  },

  hideModal() {
    this.setData({
      showModal: false
    });
  },

  preventClose() {
    // 空函数，阻止点击弹窗内容时关闭弹窗
  },

  onInputChange(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({
      [`formData.${field}`]: e.detail.value
    });
  },

  onAdminSwitchChange(e) {
    this.setData({
      'formData.isAdmin': e.detail.value
    });
  },

  saveUser() {
    const { formData } = this.data;
    const app = getApp();

    wx.showLoading({ title: '保存中...' });

    app.request(`/api/users/${formData.id}`, 'PUT', formData)
      .then(() => {
        wx.hideLoading();
        wx.showToast({
          title: '保存成功',
          icon: 'success'
        });
        this.hideModal();
        this.refresh();
      })
      .catch(err => {
        wx.hideLoading();
        wx.showToast({
          title: '保存失败',
          icon: 'none'
        });
      });
  }
})
