// category.js
const app = getApp();

Page({
  data: {
    tags: [], // 分类标签列表
    currentTag: '', // 当前选中的分类标签
    novels: [], // 小说列表
    page: 0, // 当前页码
    size: 12, // 每页数量
    hasMore: true, // 是否还有更多数据
    loading: false, // 是否正在加载
    filter: { // 筛选条件
      status: '', // 状态：''-全部，'连载中'，'已完结'
      sort: 'popular' // 排序：'popular'-最热门，'new'-新上架，'click'-最多点击
    }
  },

  onLoad(options) {
    // 处理分类参数
    if (options.type && options.type !== 'all') {
      // 映射分类类型到标签名称
      const typeMap = {
        'xuanhuan': '玄幻',
        'xianxia': '仙侠',
        'wuxia': '武侠',
        'city': '都市',
        'history': '历史',
        'scifi': '科幻',
        'game': '游戏',
        'military': '军事',
        'lingyi': '灵异',
        'erciyuan': '二次元'
      };
      
      const tagName = typeMap[options.type] || '';
      this.setData({
        currentTag: tagName
      });
    }
    
    // 加载分类标签和初始数据
    this.loadTags();
    this.loadNovels();
  },

  // 加载分类标签
  loadTags() {
    const app = getApp();
    app.request('/tags', 'GET')
      .then(tags => {
        this.setData({
          tags: tags
        });
      })
      .catch(err => {
        console.error('加载分类标签失败:', err);
        wx.showToast({
          title: '加载分类失败',
          icon: 'none'
        });
      });
  },

  // 切换分类标签
  switchTag(e) {
    const tag = e.currentTarget.dataset.tag;
    this.setData({
      currentTag: tag,
      novels: [],
      page: 0,
      hasMore: true
    });
    this.loadNovels();
  },

  // 切换筛选条件
  switchFilter(e) {
    const { type, value } = e.currentTarget.dataset;
    const filter = this.data.filter;
    filter[type] = value;
    this.setData({
      filter: filter,
      novels: [],
      page: 0,
      hasMore: true
    });
    this.loadNovels();
  },

  // 加载小说列表
    loadNovels() {
        if (this.data.loading || !this.data.hasMore) {
            return;
        }

        this.setData({
            loading: true
        });

        const app = getApp();
        const { currentTag, page, size, filter } = this.data;
        let url = '';
        let statusParam = '';

        // 如果有状态筛选，添加状态参数
        if (filter.status) {
            statusParam = `&status=${encodeURIComponent(filter.status)}`;
        }

        // 添加排序参数
        const sortParam = `&sort=${filter.sort}`;

        // 根据分类标签和筛选条件构建API请求URL
        if (currentTag) {
            // 有分类标签，使用分类搜索API
            url = `/novels/tag/name/${encodeURIComponent(currentTag)}?page=${page}&size=${size}${statusParam}${sortParam}`;
        } else {
            // 没有分类标签，使用全部小说API
            url = `/novels?page=${page}&size=${size}${statusParam}${sortParam}`;
        }

    app.request(url, 'GET')
      .then(res => {
        // 处理小说数据
        let processedNovels = res.map(novel => {
          // 处理封面图片路径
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
            type: novel.tags ? novel.tags.split(',')[0] : '未知',
            status: novel.status || '未知',
            totalClick: novel.total_click || novel.totalClick || 0,
            totalRecommend: novel.total_recommend || novel.totalRecommend || 0
          };
        });

        // 排序由后端处理，前端不再需要排序
        

        // 合并数据
        const novels = this.data.novels.concat(processedNovels);

        this.setData({
          novels: novels,
          page: this.data.page + 1,
          hasMore: processedNovels.length === this.data.size,
          loading: false
        });
      })
      .catch(err => {
        console.error('加载小说列表失败:', err);
        this.setData({
          loading: false
        });
        wx.showToast({
          title: '加载小说失败',
          icon: 'none'
        });
      });
  },

  // 加载更多
  loadMore() {
    this.loadNovels();
  },

  // 跳转到小说详情页
  goToNovelDetail(e) {
    const novelId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/novelDetail/novelDetail?id=${novelId}`
    });
  }
});