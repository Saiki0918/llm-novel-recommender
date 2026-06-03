// rankingDetail.js
const app = getApp();

Page({
  data: {
    // 榜单类型列表
    rankingTabs: [
      { type: 'click', name: '畅销榜' },
      { type: 'recommend', name: '人气榜' },
      { type: 'completed', name: '完结榜' },
      { type: 'serialized', name: '连载榜' }
    ],
    currentRankingType: 'click', // 当前选中的榜单类型
    novels: [],
    page: 0, // 后端使用的页码，从0开始
    currentPage: 1, // 显示给用户的页码，从1开始
    size: 20, // 每页20条数据
    hasMore: true,
    total: 0, // 总条数
    totalPages: 1, // 总页数
    status: '' // 用于存储小说状态（已完结/连载中）
  },

  onLoad: function(options) {
    // 获取传递的排行榜类型，如果没有则使用默认值
    let rankingType = options.type || 'click';
    let status = '';
    
    // 映射首页传递的类型到正确的榜单类型
    const typeMap = {
      'bestseller': 'click',   // 畅销榜
      'popular': 'recommend',  // 人气榜
      'completed': 'completed', // 完结榜
      'serialized': 'serialized' // 连载榜
    };
    
    // 如果是首页传递的类型，映射到正确的榜单类型
    if (typeMap[rankingType]) {
      rankingType = typeMap[rankingType];
    }
    
    // 设置对应的状态
    if (rankingType === 'completed') {
      status = '已完结';
    } else if (rankingType === 'serialized') {
      status = '连载中';
    }
    
    this.setData({
      currentRankingType: rankingType,
      status: status
    });
    
    // 加载初始数据
    this.loadNovels();
  },

  // 切换榜单
  switchRanking: function(e) {
    const rankingType = e.currentTarget.dataset.type;
    let status = '';
    
    // 根据榜单类型设置对应的状态
    if (rankingType === 'completed') {
      status = '已完结';
    } else if (rankingType === 'serialized') {
      status = '连载中';
    }
    
    this.setData({
      currentRankingType: rankingType,
      status: status,
      novels: [],
      page: 0,
      hasMore: true
    });
    this.loadNovels();
  },

  // 加载小说数据
  loadNovels: function() {
    if (!this.data.hasMore) {
      return;
    }

    wx.showLoading({
      title: '加载中...',
    });

    const app = getApp();
    const { currentRankingType, page, size, status } = this.data;
    let url = '';

    // 根据排行榜类型构建API URL（注意：不要添加/api前缀，app.request会自动添加）
    switch (currentRankingType) {
      case 'click':
        // 畅销榜：按点击量排序
        url = `/novels/top/click?page=${page}&size=${size}`;
        break;
      case 'recommend':
        // 人气榜：按推荐度排序
        url = `/novels/top/recommend?page=${page}&size=${size}`;
        break;
      case 'completed':
        // 完结榜：只显示已完结的小说，按点击量排序
        url = `/novels/status/已完结?page=${page}&size=${size}`;
        break;
      case 'serialized':
        // 连载榜：只显示连载中的小说，按点击量排序
        url = `/novels/status/连载中?page=${page}&size=${size}`;
        break;
      default:
        url = `/novels/top/click?page=${page}&size=${size}`;
    }

    // 使用app.request方法发送请求，自动处理URL前缀和token
    app.request(url, 'GET')
      .then(res => {
        if (res && Array.isArray(res)) {
          let newNovels = res;
          
          // 处理封面图片路径，生成完整的URL
          newNovels = newNovels.map(novel => {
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
            
            // 更新小说对象的封面图片路径
            return {
              ...novel,
              coverImage: coverImage
            };
          });
          
          // 对小说进行排序，与首页保持一致
          // 畅销榜、完结榜、连载榜按点击量排序
          // 人气榜按推荐度排序
          newNovels.sort((a, b) => {
            if (currentRankingType === 'recommend') {
              // 人气榜按推荐度排序
              const recommendA = a.total_recommend || a.totalRecommend || 0;
              const recommendB = b.total_recommend || b.totalRecommend || 0;
              return recommendB - recommendA;
            } else {
              // 其他榜单按点击量排序
              const clickA = a.total_click || a.totalClick || 0;
              const clickB = b.total_click || b.totalClick || 0;
              return clickB - clickA;
            }
          });
          
          // 计算总条数，假设后端没有返回总条数，我们通过当前页数和每页数量来估算
          // 实际应用中，建议后端返回总条数
          const isLastPage = newNovels.length < size;
          const estimatedTotal = isLastPage ? (page * size + newNovels.length) : (page + 2) * size; // 假设还有下一页
          let totalPages;
          
          if (isLastPage) {
            // 如果是最后一页，总页数就是当前页码
            totalPages = page + 1;
          } else {
            // 如果不是最后一页，暂时无法确定总页数，显示为"当前页码/更多"
            totalPages = '更多';
          }
          
          this.setData({
            novels: newNovels,
            hasMore: !isLastPage,
            total: estimatedTotal,
            totalPages: totalPages,
            currentPage: page + 1 // 当前显示的页码是page + 1
          });
        } else {
          this.setData({
            hasMore: false,
            novels: [],
            totalPages: 1,
            currentPage: 1
          });
        }
      })
      .catch(error => {
        console.error('加载小说失败:', error);
        this.setData({
          hasMore: false,
          novels: []
        });
      })
      .finally(() => {
        wx.hideLoading();
      });
  },

  // 上一页
  prevPage: function() {
    if (this.data.page > 0) {
      this.setData({
        page: this.data.page - 1,
        novels: []
      });
      this.loadNovels();
    }
  },

  // 下一页
  nextPage: function() {
    if (this.data.hasMore) {
      this.setData({
        page: this.data.page + 1,
        novels: []
      });
      this.loadNovels();
    }
  },

  // 返回上一页
  goBack: function() {
    wx.navigateBack();
  },

  // 跳转到小说详情页
  goToNovelDetail: function(e) {
    const novelId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/novelDetail/novelDetail?id=${novelId}`
    });
  }
});