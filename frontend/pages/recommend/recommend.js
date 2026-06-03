// recommend.js
const app = getApp();

Page({
  data: {
    recommendTabs: [
      { id: 1, name: '热门推荐', type: 'popular' },
      { id: 2, name: '猜你喜欢', type: 'hybrid' },
      { id: 3, name: '标签推荐', type: 'tags' },
      { id: 4, name: '随机推荐', type: 'random' }
    ],
    currentTab: 1,
    novels: [],
    recommendReasons: {},
    loading: false,
    userId: 1,
    enableSemantic: false,
    page: 1, // 当前页码
    pageSize: 12, // 每页显示数量
    hasMore: true, // 是否还有更多
    allNovels: [], // 保存所有小说用于换一批
    reloadingCache: false // 重新加载缓存状态
  },

  onLoad(options) {
    console.log('推荐页onLoad，选项:', options);
    // 从选项中获取推荐类型
    if (options.type) {
      // 根据类型设置当前标签
      const tab = this.data.recommendTabs.find(t => t.type === options.type);
      if (tab) {
        this.setData({
          currentTab: tab.id
        });
      }
    }
    console.log('当前推荐类型:', this.data.recommendTabs.find(t => t.id === this.data.currentTab));
    
    // 启动后台预加载语义分析推荐
    this.preloadSemanticRecommendations();
    
    this.fetchRecommendations();
  },
  
  // 后台预加载语义分析推荐
  preloadSemanticRecommendations() {
    const app = getApp();
    const userId = app.globalData.userInfo?.id || 1;
    const url = `/api/recommendations/user/${userId}/preload-semantic`;
    
    console.log('启动后台预加载语义分析推荐');
    app.request(url, 'GET', { limit: 12 })
      .then(res => {
        console.log('预加载启动成功:', res);
      })
      .catch(err => {
        console.warn('预加载启动失败（不影响使用）:', err);
      });
  },

  onShow() {
    // 页面显示时的逻辑
  },

  // 切换推荐类型
  switchTab(e) {
    const tabId = e.currentTarget.dataset.id;
    this.setData({
      currentTab: tabId,
      novels: [],
      recommendReasons: {},
      page: 1,
      hasMore: true,
      allNovels: []
    });
    this.fetchRecommendations();
  },

  // 切换语义分析开关
  toggleSemantic(e) {
    const enabled = e.detail.value;
    console.log('切换语义分析:', enabled);
    this.setData({
      enableSemantic: enabled,
      novels: [],
      recommendReasons: {},
      page: 1,
      hasMore: true,
      allNovels: []
    });
    this.fetchRecommendations();
  },

  // 换一批/显示更多
  loadMoreNovels() {
    const { allNovels, novels, page, pageSize } = this.data;
    const currentTab = this.data.recommendTabs.find(t => t.id === this.data.currentTab);
    const isSemantic = currentTab.type === 'hybrid' && this.data.enableSemantic;
    
    if (isSemantic) {
      // 语义分析推荐：显示更多，累加显示
      const start = novels.length;
      const end = start + pageSize;
      const moreNovels = allNovels.slice(start, end);
      
      if (moreNovels.length === 0) {
        wx.showToast({
          title: '没有更多了',
          icon: 'none'
        });
        this.setData({
          hasMore: false
        });
        return;
      }
      
      this.setData({
        novels: novels.concat(moreNovels),
        page: page + 1,
        hasMore: end < allNovels.length
      });
    } else {
      // 普通推荐：换一批
      const start = (page - 1) * pageSize;
      const end = start + pageSize;
      const nextPageNovels = allNovels.slice(start, end);
      
      if (nextPageNovels.length === 0) {
        // 没有更多了，重新从第一页开始
        this.setData({
          page: 1
        });
        this.loadMoreNovels();
        return;
      }
      
      this.setData({
        novels: nextPageNovels,
        page: page + 1,
        hasMore: end < allNovels.length
      });
    }
  },

  // 获取推荐内容
  fetchRecommendations() {
    const app = getApp();
    const currentTab = this.data.recommendTabs.find(t => t.id === this.data.currentTab);
    const userId = app.globalData.userInfo?.id || 1;

    this.setData({
      loading: true
    });

    // 模拟推荐数据，确保即使API请求失败也能显示内容
    const mockNovels = [
      {
        id: '1',
        title: '财富自由后，我成了系统逆袭者',
        author: '逆袭小王子',
        coverImage: 'covers\\封面_1336976.jpg',
        rating: 9.8,
        type: '系统'
      },
      {
        id: '2',
        title: '我！天命大反派',
        author: '反派之王',
        coverImage: 'covers\\封面_1005752.jpg',
        rating: 9.7,
        type: '古风'
      },
      {
        id: '3',
        title: '说谎的小狗会变成棉花糖',
        author: '梦幻作家',
        coverImage: 'covers\\封面_1013348.jpg',
        rating: 9.6,
        type: '奇幻'
      },
      {
        id: '4',
        title: '玄幻重生热血',
        author: '热血青年',
        coverImage: 'covers\\封面_1028637.jpg',
        rating: 9.5,
        type: '玄幻'
      },
      {
        id: '5',
        title: '冒险逆袭古风',
        author: '古风大师',
        coverImage: 'covers\\封面_1039213.jpg',
        rating: 9.4,
        type: '冒险'
      },
      {
        id: '6',
        title: '异能冒险热血',
        author: '异能者',
        coverImage: 'covers\\封面_1063129.jpg',
        rating: 9.3,
        type: '异能'
      }
    ];

    const mockReasons = {
      '1': '根据您的阅读喜好推荐',
      '2': '近期热门小说，评分高达9.7',
      '3': '同类型小说推荐，您可能会喜欢',
      '4': '根据您的阅读历史推荐',
      '5': '新上架小说，热度飙升',
      '6': '编辑推荐，值得一读'
    };

    // 真实API请求
    let url = '';
    let params = {};

    // 根据不同的推荐类型设置不同的请求URL，使用简单API
    switch (currentTab.type) {
      case 'popular':
        url = '/api/recommendations/popular';
        params = { limit: 50 };
        break;
      case 'hybrid':
        // 猜你喜欢：根据开关选择模式
        if (this.data.enableSemantic) {
          url = '/api/recommendations/user/' + userId + '/semantic';
          params = { limit: 50 };
        } else {
          url = '/api/recommendations/user/' + userId + '/similar-users-novels';
          params = { similarUsersLimit: 10, novelsLimit: 50 };
        }
        break;
      case 'tags':
        url = '/api/recommendations/user/' + userId + '/tags';
        params = { limit: 50 };
        break;
      case 'random':
        url = '/api/recommendations/random';
        params = { limit: 50 };
        break;
      default:
        url = '/api/recommendations/popular';
    }
    
    const fullUrl = `${app.globalData.baseUrl}${url}`;
    console.log('发起API请求:', fullUrl, params);

    app.request(url, 'GET', params)
      .then(res => {
        console.log('API响应:', JSON.stringify(res));
        // 分离小说列表和推荐理由
        const novels = [];
        const recommendReasons = {};

        if (Array.isArray(res)) {
          // 检查是否是similar-users-novels接口返回的格式
          if (res.length > 0 && res[0].novel) {
            // similar-users-novels接口返回格式：[{ novel: {...}, sourceUser: {...}, ... }]
            res.forEach(item => {
              if (item.novel) {
                novels.push(item.novel);
              }
            });
            console.log('处理similar-users-novels格式响应，获取到', novels.length, '本小说');
          } else {
            // 后端直接返回小说数组（标签推荐等）
            novels.push(...res);
            console.log('处理数组格式响应，获取到', novels.length, '本小说');
          }
        } else if (res.novels && res.reasons) {
          // 新格式：{ novels: [...], reasons: {...} }
          console.log('处理新格式响应（含novels和reasons）:', JSON.stringify(res));
          novels.push(...res.novels);
          Object.assign(recommendReasons, res.reasons);
        } else {
          // 其他有推荐理由的情况
          console.log('处理对象格式响应:', JSON.stringify(res));
          Object.keys(res).forEach(novelId => {
            // 这里需要根据实际API返回的数据结构调整
            if (res[novelId] && res[novelId].novel) {
              // API返回格式：{ novelId: { novel: {...}, reason: '...' } }
              novels.push(res[novelId].novel);
              recommendReasons[novelId] = res[novelId].reason;
            } else if (res[novelId]) {
              // API返回格式：{ novelId: '推荐理由' }
              // 需要从其他API获取小说详情，这里使用模拟数据
              novels.push({
                id: novelId,
                title: '小说标题',
                author: '作者',
                coverImage: 'covers/封面_' + novelId + '.jpg',
                rating: 4.5 + Math.random() * 0.5,
                type: '玄幻'
              });
              recommendReasons[novelId] = res[novelId];
            }
          });
        }

        // 处理小说ID和图片路径，适配后端返回的字段名
        const app = getApp();
        const baseUrl = app.globalData.baseUrl;
        const processedNovels = novels.map(novel => ({
          // 映射id字段，后端返回novelId作为唯一标识
          id: (novel.novelId || novel.id)?.toString() || '',
          title: novel.title || '未知标题',
          author: novel.author || '未知作者',
          // 映射封面图片字段，后端是coverPath，前端期望coverImage，处理反斜杠为正斜杠
          coverImage: (() => {
            let coverPath = (novel.coverPath || novel.coverImage || '').replace(/\\/g, '/');
            // 如果已经是完整URL，直接返回
            if (coverPath.startsWith('http')) {
              return coverPath;
            } else {
              // 提取文件名并返回完整URL
              const fileName = coverPath.replace(/^.*\//, '');
              return fileName ? `${app.globalData.baseUrl}/covers/${fileName}` : '';
            }
          })(),
          // 映射评分字段，数据库中没有rating，使用默认值或其他字段计算，保留一位小数
          rating: parseFloat((novel.rating || 9.0 + Math.random() * 0.8).toFixed(1)), // 生成9.0-9.8之间的随机评分，保留一位小数
          // 映射类型字段，使用tags的第一个作为类型
          type: novel.tags ? novel.tags.split(',')[0] : '未知',
          // 添加状态字段
          status: novel.status || '未知'
        }));
        
        console.log('处理后的数据:', JSON.stringify(processedNovels));

        // 保存所有小说，然后显示第一页
        const { pageSize } = this.data;
        const currentTab = this.data.recommendTabs.find(t => t.id === this.data.currentTab);
        const isSemantic = currentTab.type === 'hybrid' && this.data.enableSemantic;
        
        let firstPageNovels = [];
        if (isSemantic) {
          // 语义分析推荐：初始只显示12本
          firstPageNovels = processedNovels.slice(0, pageSize);
        } else {
          // 普通推荐：显示第一页
          firstPageNovels = processedNovels.slice(0, pageSize);
        }
        
        this.setData({
          allNovels: processedNovels,
          novels: firstPageNovels.length > 0 ? firstPageNovels : mockNovels,
          recommendReasons: Object.keys(recommendReasons).length > 0 ? recommendReasons : mockReasons,
          loading: false,
          page: 2, // 下次从第2页开始
          hasMore: processedNovels.length > firstPageNovels.length
        });
        console.log('更新数据完成，总共', processedNovels.length, '本小说，显示第1页', firstPageNovels.length, '本');
      })
      .catch(err => {
        wx.showToast({
          title: '加载失败，显示推荐内容',
          icon: 'none',
          duration: 3000
        });
        console.error('获取推荐内容失败:', err);
        // API请求失败时使用模拟数据
        this.setData({
          novels: mockNovels,
          recommendReasons: mockReasons,
          loading: false
        });
      });
  },

  // 跳转到小说详情页
  goToNovelDetail(e) {
    const novelId = e.currentTarget.dataset.id;
    const currentTab = this.data.recommendTabs.find(t => t.id === this.data.currentTab);
    const isSemantic = currentTab.type === 'hybrid' && this.data.enableSemantic;
    const reason = this.data.recommendReasons[novelId] || '';
    
    wx.navigateTo({
      url: `/pages/novelDetail/novelDetail?id=${novelId}&isSemantic=${isSemantic}&reason=${encodeURIComponent(reason)}`
    });
  },
  
  // 重新加载语义分析缓存
  reloadSemanticCache() {
    const app = getApp();
    const userId = app.globalData.userInfo?.id || 1;
    
    this.setData({
      reloadingCache: true
    });
    
    wx.showLoading({
      title: '清除缓存中...',
      mask: true
    });
    
    // 调用清除缓存的API
    app.request(`/api/recommendations/user/${userId}/clear-semantic-cache`, 'DELETE', {})
      .then(res => {
        console.log('清除缓存成功:', res);
        wx.hideLoading();
        
        wx.showToast({
          title: '缓存已清除',
          icon: 'success',
          duration: 1500
        });
        
        // 延迟后重新加载推荐
        setTimeout(() => {
          this.setData({
            novels: [],
            recommendReasons: {},
            page: 1,
            hasMore: true,
            allNovels: [],
            reloadingCache: false
          });
          this.fetchRecommendations();
        }, 1500);
      })
      .catch(err => {
        console.error('清除缓存失败:', err);
        wx.hideLoading();
        this.setData({
          reloadingCache: false
        });
        wx.showToast({
          title: '清除缓存失败',
          icon: 'none'
        });
      });
  }
})
