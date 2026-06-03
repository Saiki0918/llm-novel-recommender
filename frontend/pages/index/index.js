// index.js
const app = getApp();

Page({
  data: {
    rankingTabs: [
      { id: 1, name: '畅销榜', type: 'bestseller' },
      { id: 2, name: '人气榜', type: 'popular' },
      { id: 3, name: '完结榜', type: 'completed' },
      { id: 4, name: '连载榜', type: 'serialized' }
    ],
    currentRanking: 1,
    rankingNovels: [],
    banners: [
      { id: 1, title: '热门推荐', subtitle: '精选好书', bgClass: 'banner-1' },
      { id: 2, title: '新书上架', subtitle: '新鲜出炉', bgClass: 'banner-2' },
      { id: 3, title: '限时免费', subtitle: '错过不再有', bgClass: 'banner-3' }
    ],
    // 模拟不同榜单的不同数据
    mockDatas: {
      bestseller: [
        { id: '1', title: '无敌天命', author: '青鸾峰上', coverImage: '', type: '热血', status: '连载中', totalClick: 150000, totalRecommend: 8500 },
        { id: '2', title: '我！天命大反派', author: '反派之王', coverImage: '', type: '古风', status: '连载中', totalClick: 120000, totalRecommend: 9200 },
        { id: '3', title: '玄幻重生热血', author: '热血青年', coverImage: '', type: '玄幻', status: '连载中', totalClick: 110000, totalRecommend: 8800 },
        { id: '4', title: '说谎的小狗会变成棉花糖', author: '梦幻作家', coverImage: '', type: '奇幻', status: '连载中', totalClick: 98000, totalRecommend: 7600 },
        { id: '5', title: '冒险逆袭古风', author: '古风大师', coverImage: '', type: '冒险', status: '连载中', totalClick: 85000, totalRecommend: 6500 },
        { id: '6', title: '异能冒险热血', author: '异能者', coverImage: '', type: '异能', status: '连载中', totalClick: 78000, totalRecommend: 7200 }
      ],
      popular: [
        { id: '7', title: '剑来', author: '烽火戏诸侯', coverImage: '', type: '玄幻', status: '已完结', totalClick: 200000, totalRecommend: 15000 },
        { id: '8', title: '凡人修仙传', author: '忘语', coverImage: '', type: '仙侠', status: '已完结', totalClick: 180000, totalRecommend: 13000 },
        { id: '9', title: '诡秘之主', author: '爱潜水的乌贼', coverImage: '', type: '奇幻', status: '已完结', totalClick: 170000, totalRecommend: 12500 },
        { id: '10', title: '庆余年', author: '猫腻', coverImage: '', type: '历史', status: '已完结', totalClick: 160000, totalRecommend: 12000 },
        { id: '11', title: '斗罗大陆', author: '唐家三少', coverImage: '', type: '玄幻', status: '已完结', totalClick: 155000, totalRecommend: 11500 },
        { id: '12', title: '斗破苍穹', author: '天蚕土豆', coverImage: '', type: '玄幻', status: '已完结', totalClick: 150000, totalRecommend: 11000 }
      ],
      completed: [
        { id: '13', title: '凡人修仙传', author: '忘语', coverImage: '', type: '仙侠', status: '已完结', totalClick: 180000, totalRecommend: 13000 },
        { id: '14', title: '诡秘之主', author: '爱潜水的乌贼', coverImage: '', type: '奇幻', status: '已完结', totalClick: 170000, totalRecommend: 12500 },
        { id: '15', title: '庆余年', author: '猫腻', coverImage: '', type: '历史', status: '已完结', totalClick: 160000, totalRecommend: 12000 },
        { id: '16', title: '斗罗大陆', author: '唐家三少', coverImage: '', type: '玄幻', status: '已完结', totalClick: 155000, totalRecommend: 11500 },
        { id: '17', title: '斗破苍穹', author: '天蚕土豆', coverImage: '', type: '玄幻', status: '已完结', totalClick: 150000, totalRecommend: 11000 },
        { id: '18', title: '武动乾坤', author: '天蚕土豆', coverImage: '', type: '玄幻', status: '已完结', totalClick: 145000, totalRecommend: 10500 }
      ],
      serialized: [
        { id: '20', title: '无敌天命', author: '青鸾峰上', coverImage: '', type: '热血', status: '连载中', totalClick: 150000, totalRecommend: 8500 },
        { id: '21', title: '我！天命大反派', author: '反派之王', coverImage: '', type: '古风', status: '连载中', totalClick: 120000, totalRecommend: 9200 },
        { id: '22', title: '玄幻重生热血', author: '热血青年', coverImage: '', type: '玄幻', status: '连载中', totalClick: 110000, totalRecommend: 8800 },
        { id: '23', title: '雪中悍刀行', author: '烽火戏诸侯', coverImage: '', type: '武侠', status: '连载中', totalClick: 140000, totalRecommend: 10000 },
        { id: '24', title: '大奉打更人', author: '卖报小郎君', coverImage: '', type: '玄幻', status: '连载中', totalClick: 135000, totalRecommend: 9800 },
        { id: '25', title: '一念永恒', author: '耳根', coverImage: '', type: '仙侠', status: '连载中', totalClick: 130000, totalRecommend: 9500 }
      ]
    }
  },

  onLoad() {
    console.log('首页onLoad开始');
    console.log('初始数据:', this.data);
    // 检查微信开发者工具配置
    this.checkDevToolsConfig();
    this.fetchRankingData();
  },

  onShow() {
    // 页面显示时的逻辑
  },

  onPullDownRefresh() {
    // 下拉刷新逻辑
    this.fetchRankingData();
    wx.stopPullDownRefresh();
  },

  // 检查微信开发者工具配置
  checkDevToolsConfig() {
    wx.showModal({
      title: '开发提示',
      content: '请确保已在微信开发者工具中设置:\n1. 详情 -> 本地设置 -> 勾选"不校验合法域名"\n2. 这样才能正常调用API获取真实数据',
      showCancel: false,
      confirmText: '知道了'
    });
  },

  // 切换排行榜
  switchRanking(e) {
    const rankingId = e.currentTarget.dataset.id;
    this.setData({
      currentRanking: rankingId,
      rankingNovels: []
    });
    this.fetchRankingData();
  },

  // 获取排行榜数据
  fetchRankingData() {
    console.log('开始获取排行榜数据');
    const app = getApp();
    const currentTab = this.data.rankingTabs.find(t => t.id === this.data.currentRanking);
    
    try {
      wx.showLoading({
        title: '加载中...'
      });

      // 根据不同榜单类型调用不同API
      let apiUrl = '';
      let sortField = '';
      switch (currentTab.type) {
        case 'bestseller':
          // 畅销榜：按点击量排序
          apiUrl = '/novels/top/click';
          break;
        case 'popular':
          // 人气榜：按推荐度排序
          apiUrl = '/novels/top/recommend';
          break;
        case 'completed':
          // 完结榜：只显示已完结的小说，按点击量排序
          apiUrl = '/novels/status/已完结';
          sortField = 'total_click';
          break;
        case 'serialized':
          // 连载榜：只显示连载中的小说，按点击量排序
          apiUrl = '/novels/status/连载中';
          sortField = 'total_click';
          break;
        default:
          apiUrl = '/novels/top/click';
      }

      console.log('准备调用API:', apiUrl);
      console.log('当前app.globalData:', app.globalData);

      // 调用真实API获取排行榜数据
      app.request(apiUrl, 'GET')
        .then(res => {
          console.log('排行榜API响应:', res);
          
          // 处理小说数据，适配前端需求
          let rankingNovels = [];
          if (Array.isArray(res)) {
            console.log('API返回的小说数量:', res.length);
            console.log('API返回的前3本小说:', res.slice(0, 3));
            
            // 根据不同榜单类型进行二次排序
            let sortedNovels = [...res];
            
            // 排序逻辑
            let sortFn;
            if (currentTab.type === 'bestseller' || sortField === 'total_click') {
              // 畅销榜、完结榜、连载榜按点击量排序
              sortFn = (a, b) => {
                const clickA = a.total_click || a.totalClick || 0;
                const clickB = b.total_click || b.totalClick || 0;
                return clickB - clickA;
              };
            } else if (currentTab.type === 'popular') {
              // 人气榜按推荐度排序
              sortFn = (a, b) => {
                const recommendA = a.total_recommend || a.totalRecommend || 0;
                const recommendB = b.total_recommend || b.totalRecommend || 0;
                return recommendB - recommendA;
              };
            } else {
              // 其他情况按综合评分排序
              sortFn = (a, b) => {
                const scoreA = (a.total_click || a.totalClick || 0) + (a.total_recommend || a.totalRecommend || 0);
                const scoreB = (b.total_click || b.totalClick || 0) + (b.total_recommend || b.totalRecommend || 0);
                return scoreB - scoreA;
              };
            }
            
            // 执行排序
            sortedNovels.sort(sortFn);
            
            // 只取前8本小说
            const topNovels = sortedNovels.slice(0, 8);
            
            rankingNovels = topNovels.map((novel, index) => {
              const click = novel.total_click || novel.totalClick || 0;
              const recommend = novel.total_recommend || novel.totalRecommend || 0;
              
              return {
                id: (novel.novelId || novel.id)?.toString() || '',
                title: novel.title || '未知标题',
                author: novel.author || '未知作者',
                // 映射封面图片字段，处理不同格式
                coverImage: this.getCorrectCoverImage(novel),
                // 使用数据库中的实际评分或点击量+推荐度计算
                rating: novel.rating ? novel.rating : Math.round(((click * 0.6 + recommend * 0.4) / 1000000) * 10) / 10 + 7, // 调整评分计算，适应真实数据
                // 使用tags的第一个作为类型
                type: novel.tags ? novel.tags.split(',')[0] : '未知',
                // 排名
                rank: index + 1,
                // 保留原始数据用于排序
                totalClick: click,
                totalRecommend: recommend,
                status: novel.status || '未知'
              };
            });
          } else {
            console.error('API返回的数据不是数组:', res);
          }

          this.setData({
            rankingNovels: rankingNovels
          });
          
          console.log('设置排行榜数据成功，共', rankingNovels.length, '本小说');
          console.log('当前榜单类型:', currentTab.name);
          console.log('显示的小说:', rankingNovels.map(n => `${n.rank}. ${n.title} (点击:${n.totalClick}, 推荐:${n.totalRecommend}, 评分:${n.rating})`));
        })
        .catch(err => {
          console.error('获取排行榜数据失败:', err);
          console.error('错误类型:', typeof err);
          console.error('错误详情:', JSON.stringify(err));
          
          // 显示详细的错误信息
          wx.showModal({
            title: 'API请求失败',
            content: `错误信息: ${err}\n请检查:\n1. 后端服务是否正在运行\n2. 微信开发者工具是否勾选了"不校验合法域名"\n3. 网络连接是否正常`,
            showCancel: false,
            confirmText: '知道了'
          });
          
          // 清空rankingNovels，不使用模拟数据
          this.setData({
            rankingNovels: []
          });
        })
        .finally(() => {
          // 确保hideLoading总是被调用，即使showLoading失败
          try {
            wx.hideLoading();
          } catch (hideError) {
            console.warn('hideLoading调用失败:', hideError);
          }
        });
    } catch (e) {
      console.error('fetchRankingData执行出错:', e);
      console.error('错误类型:', typeof e);
      console.error('错误详情:', JSON.stringify(e));
      // 确保在主函数出错时也调用hideLoading
      try {
        wx.hideLoading();
      } catch (hideError) {
        console.warn('hideLoading调用失败:', hideError);
      }
      // 显示错误信息
      wx.showModal({
        title: '获取数据失败',
        content: `执行出错: ${e}`,
        showCancel: false,
        confirmText: '知道了'
      });
      // 清空rankingNovels，不使用模拟数据
      this.setData({
        rankingNovels: []
      });
    }
  },
  
  // 获取正确的封面图片路径
  getCorrectCoverImage(novel) {
    // 处理不同来源的封面图片路径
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
        // 处理反斜杠
        finalPath = finalPath.replace(/\\/g, '/');
        // 如果是完整URL，直接返回
        if (finalPath.startsWith('http')) {
          return finalPath;
        }
        // 提取文件名
        const fileName = finalPath.replace(/^.*\//, '');
        // 返回完整的URL
        return `${app.globalData.baseUrl}/covers/${fileName}`;
      }
    }
    // 如果没有封面图片，返回默认图片
    return 'https://via.placeholder.com/120x180?text=小说封面';
  },
  
  // 生成不同榜单的不同模拟数据
  generateMockData(type) {
    // 获取对应类型的模拟数据
    const mockNovels = this.data.mockDatas[type] || [];
    
    // 根据榜单类型对模拟数据进行排序
    let sortedNovels = [...mockNovels];
    switch (type) {
      case 'popular':
        // 人气榜按推荐度排序
        sortedNovels.sort((a, b) => b.totalRecommend - a.totalRecommend);
        break;
      case 'completed':
      case 'serialized':
        // 完结榜和连载榜按综合评分（点击量+推荐度）排序
        sortedNovels.sort((a, b) => (b.totalClick + b.totalRecommend) - (a.totalClick + a.totalRecommend));
        break;
      case 'bestseller':
        // 畅销榜按点击量排序
        sortedNovels.sort((a, b) => b.totalClick - a.totalClick);
        break;
      default:
        // 默认按点击量排序
        sortedNovels.sort((a, b) => b.totalClick - a.totalClick);
    }
    
    return sortedNovels.map((novel, index) => ({
      ...novel,
      rank: index + 1,
      // 使用点击量和推荐度计算评分
      rating: Math.round(((novel.totalClick * 0.6 + novel.totalRecommend * 0.4) / 1000) * 10) / 10 + 7
    }));
  },

  // 跳转到小说详情页
  goToNovelDetail(e) {
    const novelId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/novelDetail/novelDetail?id=${novelId}`
    });
  },

  // 跳转到排行榜详情页
  goToRankingDetail(e) {
    const rankingId = this.data.currentRanking;
    const currentTab = this.data.rankingTabs.find(t => t.id === rankingId);
    let rankingType = currentTab.type;
    
    // 根据当前选中的榜单类型直接传递给详情页
    wx.navigateTo({
      url: `/pages/rankingDetail/rankingDetail?type=${rankingType}`
    });
  },

  // 跳转到搜索页
  goToSearch() {
    wx.navigateTo({
      url: '/pages/search/search'
    });
  },
  
  // 跳转到分类页
  goToCategory(e) {
    const categoryType = e.currentTarget.dataset.type || 'all';
    wx.navigateTo({
      url: `/pages/category/category?type=${categoryType}`
    });
  }
})