// admin-novel.js
const app = getApp();

Page({
  data: {
    novels: [],
    searchKeyword: '',
    page: 0,
    size: 20,
    hasMore: true,
    loading: false,
    showModal: false,
    isEdit: false,
    statusOptions: [
      { label: '连载中', value: '连载中' },
      { label: '已完结', value: '已完结' }
    ],
    statusIndex: 0,
    formData: {
      id: null,
      novelId: null,
      title: '',
      author: '',
      tags: '',
      coverPath: '',
      summary: '',
      introText: '',
      wordCount: '',
      detailUrl: '',
      status: '连载中'
    }
  },

  onLoad() {
    this.checkAdminStatus();
    this.loadNovels();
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

  // 获取正确的封面图片路径（和主页一样）
  getCorrectCoverImage(novel) {
    const coverPaths = [
      novel.cover_path,
      novel.coverPath,
      novel.coverImage,
      novel.cover_url,
      novel.coverUrl
    ];
    
    for (const path of coverPaths) {
      if (path && typeof path === 'string') {
        let finalPath = path;
        finalPath = finalPath.replace(/\\/g, '/');
        if (finalPath.startsWith('http')) {
          return finalPath;
        }
        const fileName = finalPath.replace(/^.*\//, '');
        return `${app.globalData.baseUrl}/covers/${fileName}`;
      }
    }
    return 'https://via.placeholder.com/120x180?text=小说封面';
  },

  loadNovels(refresh = false) {
    if (this.data.loading) return;
    
    const page = refresh ? 0 : this.data.page;
    
    this.setData({ loading: true });
    wx.showLoading({ title: '加载中...' });

    app.request(`/novels?page=${page}&size=${this.data.size}`, 'GET')
      .then(res => {
        wx.hideLoading();
        wx.stopPullDownRefresh();
        
        if (Array.isArray(res)) {
          const processedNovels = res.map(novel => ({
            ...novel,
            coverImage: this.getCorrectCoverImage(novel)
          }));
          const newNovels = refresh ? processedNovels : [...this.data.novels, ...processedNovels];
          this.setData({
            novels: newNovels,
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
    this.loadNovels(true);
  },

  loadMore() {
    this.loadNovels();
  },

  onSearchInput(e) {
    this.setData({
      searchKeyword: e.detail.value
    });
  },

  searchNovels() {
    if (!this.data.searchKeyword.trim()) {
      this.refresh();
      return;
    }

    wx.showLoading({ title: '搜索中...' });

    app.request(`/novels/search?keyword=${encodeURIComponent(this.data.searchKeyword)}`, 'GET')
      .then(res => {
        wx.hideLoading();
        if (Array.isArray(res)) {
          const processedNovels = res.map(novel => ({
            ...novel,
            coverImage: this.getCorrectCoverImage(novel)
          }));
          this.setData({
            novels: processedNovels,
            hasMore: false
          });
        }
      })
      .catch(err => {
        wx.hideLoading();
        wx.showToast({
          title: '搜索失败',
          icon: 'none'
        });
      });
  },

  showAddModal() {
    this.setData({
      showModal: true,
      isEdit: false,
      statusIndex: 0,
      formData: {
        id: null,
        novelId: null,
        title: '',
        author: '',
        tags: '',
        coverPath: '',
        summary: '',
        introText: '',
        wordCount: '',
        detailUrl: '',
        status: '连载中'
      }
    });
  },

  editNovel(e) {
    const id = e.currentTarget.dataset.id;
    const novel = this.data.novels.find(n => n.id === id);
    
    if (novel) {
      const statusIndex = this.data.statusOptions.findIndex(s => s.value === novel.status);
      this.setData({
        showModal: true,
        isEdit: true,
        statusIndex: statusIndex >= 0 ? statusIndex : 0,
        formData: {
          id: novel.id,
          novelId: novel.novelId,
          title: novel.title || '',
          author: novel.author || '',
          tags: novel.tags || '',
          coverPath: novel.coverPath || '',
          summary: novel.summary || '',
          introText: novel.introText || '',
          wordCount: novel.wordCount || '',
          detailUrl: novel.detailUrl || '',
          status: novel.status || '连载中'
        }
      });
    }
  },

  // 选择封面图片
  chooseCover() {
    const that = this;
    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success(res) {
        const tempFilePath = res.tempFilePaths[0];
        that.setData({
          'formData.coverPath': tempFilePath
        });
        wx.showToast({
          title: '已选择封面',
          icon: 'success'
        });
      }
    });
  },

  deleteNovel(e) {
    const id = e.currentTarget.dataset.id;
    
    wx.showModal({
      title: '提示',
      content: '确定要删除这本小说吗？',
      success: res => {
        if (res.confirm) {
          wx.showLoading({ title: '删除中...' });
          
          app.request(`/novels/${id}`, 'DELETE')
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

  onStatusChange(e) {
    const index = e.detail.detail.value;
    this.setData({
      statusIndex: index,
      'formData.status': this.data.statusOptions[index].value
    });
  },

  saveNovel() {
    const { formData, isEdit } = this.data;
    
    if (!formData.title || !formData.title.trim()) {
      wx.showToast({
        title: '请输入小说名称',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({ title: '保存中...' });

    const request = isEdit 
      ? app.request(`/novels/${formData.id}`, 'PUT', formData)
      : app.request('/novels', 'POST', formData);

    request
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
