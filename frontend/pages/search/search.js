// search.js
const app = getApp();

Page({
  data: {
    keyword: '',
    focus: true,
    showResults: false,
    loading: false,
    results: [],
    historyList: []
  },

  onLoad(options) {
    this.loadSearchHistory();
  },

  // 加载搜索历史
  loadSearchHistory() {
    const history = wx.getStorageSync('searchHistory') || [];
    this.setData({
      historyList: history
    });
  },

  // 输入事件
  onInput(e) {
    const keyword = e.detail.value;
    this.setData({
      keyword: keyword
    });
  },

  // 清除输入
  clearInput() {
    this.setData({
      keyword: '',
      showResults: false,
      results: []
    });
  },

  // 搜索事件
  onSearch() {
    const keyword = this.data.keyword.trim();
    if (!keyword) {
      return;
    }
    
    this.search(keyword);
  },

  // 取消搜索
  cancelSearch() {
    wx.navigateBack();
  },

  // 搜索历史项点击
  onHistoryItemTap(e) {
    const keyword = e.currentTarget.dataset.keyword;
    this.setData({
      keyword: keyword
    });
    this.search(keyword);
  },

  // 搜索逻辑
  search(keyword) {
    this.setData({
      showResults: true,
      loading: true,
      results: []
    });

    // 保存搜索历史
    this.saveSearchHistory(keyword);

    // 调用真实API获取搜索结果
    const app = getApp();
    
    // 使用综合搜索API端点
    app.request(`/novels/search?keyword=${encodeURIComponent(keyword)}`, 'GET')
    .then(results => {
      console.log('搜索结果:', results);
      
      // 处理小说数据，确保coverImage格式正确
      const processedResults = results.map(novel => {
        // 处理不同来源的封面图片路径
        const coverPaths = [
          novel.cover_path,
          novel.coverPath,
          novel.coverImage,
          novel.cover_url,
          novel.coverUrl
        ];
        
        let coverImage = 'https://via.placeholder.com/120x180?text=小说封面'; // 默认图片
        
        for (const path of coverPaths) {
          if (path && typeof path === 'string') {
            let finalPath = path;
            // 处理反斜杠
            finalPath = finalPath.replace(/\\/g, '/');
            // 如果是完整URL，直接返回
            if (finalPath.startsWith('http')) {
              coverImage = finalPath;
              break;
            }
            // 提取文件名
            const fileName = finalPath.replace(/^.*\//, '');
            // 返回完整的URL
            coverImage = `${app.globalData.baseUrl}/covers/${fileName}`;
            break;
          }
        }
        
        return {
          id: (novel.novelId || novel.id)?.toString() || '',
          title: novel.title || '未知标题',
          author: novel.author || '未知作者',
          coverImage: coverImage,
          // 使用tags的第一个作为类型
          type: novel.tags ? novel.tags.split(',')[0] : '未知',
          // 将tags字符串转换为数组
          tags: novel.tags ? novel.tags.split(',') : []
        };
      });
      
      this.setData({
        results: processedResults,
        loading: false
      });
    })
    .catch(err => {
      console.error('搜索失败:', err);
      
      this.setData({
        results: [],
        loading: false
      });
      
      wx.showToast({
        title: '搜索失败，请稍后重试',
        icon: 'none'
      });
    });
  },

  // 保存搜索历史
  saveSearchHistory(keyword) {
    let history = wx.getStorageSync('searchHistory') || [];
    
    // 移除重复项
    history = history.filter(item => item !== keyword);
    
    // 添加到历史记录开头
    history.unshift(keyword);
    
    // 限制历史记录数量
    if (history.length > 10) {
      history = history.slice(0, 10);
    }
    
    wx.setStorageSync('searchHistory', history);
    this.setData({
      historyList: history
    });
  },

  // 清空搜索历史
  clearHistory() {
    wx.showModal({
      title: '提示',
      content: '确定要清空搜索历史吗？',
      success: res => {
        if (res.confirm) {
          wx.removeStorageSync('searchHistory');
          this.setData({
            historyList: []
          });
        }
      }
    });
  },

  // 跳转到小说详情页
  goToNovelDetail(e) {
    const novelId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/novelDetail/novelDetail?id=${novelId}`
    });
  }
})