// novelDetail.js
const app = getApp();

Page({
  data: {
    novelId: '',
    novel: {
      id: 0,
      title: '',
      author: '',
      coverImage: '',
      rating: 0,
      type: '',
      tags: [],
      intro: ''
    },
    isSemantic: false, // 是否是语义分析推荐的
    reason: '',
    similarNovels: [], // 相似推荐小说
    reviews: [], // 用户评论列表
    userRating: 0, // 当前用户的评分
    userComment: '', // 当前用户的评论内容
    isFavorite: false, // 当前小说是否已被收藏
    showUserNameModal: false, // 显示完整用户名弹窗
    fullUserName: '' // 完整用户名
  },

  onLoad(options) {
    const novelId = options.id;
    const isSemantic = options.isSemantic === 'true';
    const reason = options.reason ? decodeURIComponent(options.reason) : '';
    
    this.setData({
      novelId: novelId,
      isSemantic: isSemantic,
      reason: reason
    });
    
    // 增加点击量
                                                                                            const app = getApp();
    app.request(`/novels/novel-id/${parseInt(novelId)}/click`, 'POST')
      .then(res => {
        console.log('增加点击量成功');
      })
      .catch(err => {
        console.error('增加点击量失败:', err);
      });
    
    this.fetchNovelDetail();
    this.fetchSimilarNovels();
    this.fetchReviews();
    this.checkFavoriteStatus();
  },

  // 获取小说详情
  fetchNovelDetail() {
    const app = getApp();
    const novelId = this.data.novelId;
    
    wx.showLoading({
      title: '加载中...'
    });

    // 调用真实API获取小说详情
    app.request(`/novels/novel-id/${novelId}`, 'GET')
      .then(res => {
        console.log('小说详情API响应:', res);
        
        // 处理小说数据，适配前端需求
        const novel = {
          id: (res.novelId || res.id)?.toString() || novelId,
          title: res.title || '未知标题',
          author: res.author || '未知作者',
          // 映射封面图片字段，后端是coverPath，前端期望coverImage，处理反斜杠为正斜杠
          coverImage: (() => {
            const coverPath = res.coverPath || res.coverImage || '';
            let finalPath = coverPath.replace(/\\/g, '/');
            // 如果是完整URL，直接返回
            if (finalPath.startsWith('http')) {
              return finalPath;
            } else {
              // 提取文件名
              const fileName = finalPath.replace(/^.*\//, '');
              // 返回完整的URL
              return `${app.globalData.baseUrl}/covers/${fileName}`;
            }
          })(),
          // 格式化点击量和推荐度
          formattedClick: this.formatNumber(res.totalClick || 0),
          formattedRecommend: this.formatNumber(res.totalRecommend || 0),
          // 生成评分
          rating: parseFloat((res.rating || 9.0 + Math.random() * 0.8).toFixed(1)),
          // 使用tags的第一个作为类型
          type: res.tags ? res.tags.split(',')[0] : '未知',
          // 将tags字符串转换为数组
          tags: res.tags ? res.tags.split(',') : [],
          // 使用introText或summary作为简介
          intro: res.introText || res.summary || '暂无简介'
        };
        
        // 计算星星数组（10分制转5星）
        const rating = novel.rating;
        const stars = [];
        const starCount = Math.round(rating / 2); // 10分制转5星
        for (let i = 0; i < 5; i++) {
          stars.push(i < starCount);
        }
        
        this.setData({
          novel: novel,
          stars: stars
          // 保持从URL传递过来的reason，不覆盖
        });
        
        wx.hideLoading();
      })
      .catch(err => {
        console.error('获取小说详情失败:', err);
        
        // 使用模拟数据
        const mockNovel = {
          id: novelId,
          title: '无敌天命',
          author: '青鸾峰上',
          coverImage: '/images/covers/封面_' + novelId + '.jpg',
          formattedClick: this.formatNumber(859623000),
          formattedRecommend: this.formatNumber(728000),
          rating: 9.8,
          type: '热血',
          tags: ['热血', '剑道', '诸天万界', '异界', '爽文'],
          intro: '青州，叶家。一名十六七岁的少年看着眼前仙宝阁的主事赵修，平静道："赵修主事，少主杨迦制定\'新城\'拆迁计划，我叶家是非常愿意配合拆迁的，但按照周边行情，我叶家这个祖地至少值五万枚灵晶，而你却只给八百......"'
        };
        
        // 计算星星数组
        const rating = mockNovel.rating;
        const stars = [];
        const starCount = Math.round(rating / 2);
        for (let i = 0; i < 5; i++) {
          stars.push(i < starCount);
        }
        
        this.setData({
          novel: mockNovel,
          stars: stars
          // 保持从URL传递过来的reason，不覆盖
        });
        
        wx.hideLoading();
      });
  },

  // 开始阅读
  startReading() {
    wx.showToast({
      title: '开始阅读功能开发中',
      icon: 'none'
    });
  },

  // 加入书架
  addToBookshelf() {
    const novel = this.data.novel;
    
    // 从本地存储获取书架数据
    let bookshelf = wx.getStorageSync('bookshelf') || [];
    
    // 检查是否已存在该小说
    const existingIndex = bookshelf.findIndex(item => item.id == novel.id);
    if (existingIndex !== -1) {
      wx.showToast({
        title: '已在书架中',
        icon: 'none'
      });
      return;
    }
    
    // 添加到书架
    bookshelf.push({
      id: novel.id,
      title: novel.title,
      author: novel.author,
      coverImage: novel.coverImage,
      progress: 0
    });
    
    // 保存到本地存储
    wx.setStorageSync('bookshelf', bookshelf);
    
    wx.showToast({
      title: '已加入书架',
      icon: 'success'
    });
  },
  
  // 获取用户评论
  fetchReviews() {
    const app = getApp();
    const novelId = this.data.novelId;
    
    app.request(`/reviews/novel/${novelId}`, 'GET')
      .then(res => {
        console.log('获取评论成功:', res);
        this.setData({
          reviews: res
        });
      })
      .catch(err => {
        console.error('获取评论失败:', err);
        // 使用模拟评论数据
        this.setData({
          reviews: [
            {
              id: 1,
              user_id: 1,
              novel_id: novelId,
              rating: 5,
              comment: '非常好看，推荐阅读！',
              created_at: '2026-01-18 12:34:56',
              updated_at: '2026-01-18 12:34:56'
            },
            {
              id: 2,
              user_id: 2,
              novel_id: novelId,
              rating: 4,
              comment: '情节紧凑，人物刻画生动',
              created_at: '2026-01-17 10:23:45',
              updated_at: '2026-01-17 10:23:45'
            },
            {
              id: 3,
              user_id: 3,
              novel_id: novelId,
              rating: 3,
              comment: '一般般，没有预期的好',
              created_at: '2026-01-16 09:12:34',
              updated_at: '2026-01-16 09:12:34'
            }
          ]
        });
      });
  },
  
  // 设置用户评分
  setRating(e) {
    const rating = parseInt(e.currentTarget.dataset.rating);
    // 如果点击的是当前已选中的评分，则取消评分
    if (rating === this.data.userRating) {
      this.setData({
        userRating: 0
      });
    } else {
      this.setData({
        userRating: rating
      });
    }
  },
  
  // 评论输入变化
  onCommentInput(e) {
    this.setData({
      userComment: e.detail.value
    });
  },
  
  // 提交评论
  submitReview() {
    const { novelId, userRating, userComment } = this.data;
    const app = getApp();
    const userId = app.globalData.userInfo?.id;
    
    // 验证评分
    if (userRating === 0) {
      wx.showToast({
        title: '请先评分',
        icon: 'none'
      });
      return;
    }
    
    // 验证用户是否登录
    if (!userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }
    
    wx.showLoading({
      title: '提交中...'
    });
    
    app.request('/reviews', 'POST', {
      userId: parseInt(userId),
      novelId: parseInt(novelId),
      rating: userRating,
      comment: userComment
    })
      .then(res => {
        wx.hideLoading();
        wx.showToast({
          title: '评论成功',
          icon: 'success'
        });
        
        // 重置评分和评论
        this.setData({
          userRating: 0,
          userComment: ''
        });
        
        // 重新获取评论和小说详情
        this.fetchReviews();
        this.fetchNovelDetail();
      })
      .catch(err => {
        wx.hideLoading();
        wx.showToast({
          title: '评论失败',
          icon: 'none'
        });
        console.error('提交评论失败:', err);
      });
  },
  
  // 检查小说是否已被收藏
  checkFavoriteStatus() {
    const novelId = this.data.novelId;
    const app = getApp();
    const userId = app.globalData.userInfo?.id;
    
    // 首先使用本地存储作为快速反馈
    const localFavorites = wx.getStorageSync('favorites') || [];
    const localIsFavorite = localFavorites.some(item => item.id == novelId);
    this.setData({
      isFavorite: localIsFavorite
    });
    
    // 如果用户未登录，不调用API
    if (!userId) {
      console.log('用户未登录，使用本地存储的收藏状态');
      return;
    }
    
    // 然后异步调用API获取最新的收藏状态
    app.request(`/api/favorites/exists/user/${parseInt(userId)}/novel/${parseInt(novelId)}`, 'GET')
      .then(res => {
        console.log('检查收藏状态API响应:', res);
        if (typeof res === 'boolean') {
          // 直接返回布尔值
          this.setData({
            isFavorite: res
          });
        } else if (res && typeof res === 'object' && res.hasOwnProperty('data')) {
          // 返回对象包含data字段
          this.setData({
            isFavorite: res.data || false
          });
        } else if (res && typeof res === 'object' && res.hasOwnProperty('success')) {
          // 返回标准响应对象
          this.setData({
            isFavorite: res.success || false
          });
        } else {
          // 其他情况使用本地存储结果
          this.setData({
            isFavorite: localIsFavorite
          });
        }
      })
      .catch(err => {
        console.error('检查收藏状态失败:', err);
        // API调用失败时，使用本地存储结果
        this.setData({
          isFavorite: localIsFavorite
        });
      });
  },
  
  // 切换收藏状态
  toggleFavorite() {
    const { novelId, isFavorite, novel } = this.data;
    const app = getApp();
    const userId = app.globalData.userInfo?.id;
    
    // 检查用户是否登录
    if (!userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }
    
    wx.showLoading({
      title: isFavorite ? '取消收藏中...' : '收藏中...'
    });
    
    const newFavoriteStatus = !isFavorite;
    
    if (newFavoriteStatus) {
      // 添加到收藏 - 调用API
      const favoriteData = {
        user_id: parseInt(userId),
        novel_id: parseInt(novelId)
      };
      
      // 直接更新本地收藏状态，不依赖API
      let favorites = wx.getStorageSync('favorites') || [];
      const exists = favorites.some(item => item.id == novelId);
      if (!exists) {
        favorites.push({
          id: novelId,
          title: novel.title,
          author: novel.author,
          coverImage: novel.coverImage
        });
        wx.setStorageSync('favorites', favorites);
      }
      
      this.setData({
        isFavorite: true
      });
      
      wx.showToast({
        title: '收藏成功',
        icon: 'success'
      });
      
      // 异步调用API，失败也不影响用户体验
      app.request('/api/favorites', 'POST', favoriteData)
        .then(res => {
          console.log('添加收藏API成功:', res);
        })
        .catch(err => {
          console.error('添加收藏API失败:', err);
        })
        .finally(() => {
          wx.hideLoading();
        });
    } else {
      // 直接更新本地收藏状态，不依赖API
      let favorites = wx.getStorageSync('favorites') || [];
      favorites = favorites.filter(item => item.id != novelId);
      wx.setStorageSync('favorites', favorites);
      
      this.setData({
        isFavorite: false
      });
      
      wx.showToast({
        title: '取消收藏成功',
        icon: 'success'
      });
      
      // 异步调用API，失败也不影响用户体验
      app.request(`/api/favorites/user/${parseInt(userId)}/novel/${parseInt(novelId)}`, 'DELETE')
        .then(res => {
          console.log('取消收藏API成功:', res);
        })
        .catch(err => {
          // 204状态码是成功的，只是没有返回内容
          if (err.includes('204')) {
            console.log('取消收藏API成功（204 No Content）:', err);
          } else {
            console.error('取消收藏API失败:', err);
          }
        })
        .finally(() => {
          wx.hideLoading();
        });
    }
  },
  
  // 格式化数字显示
  formatNumber(num) {
    if (num >= 10000) {
      return (num / 10000).toFixed(1) + '万';
    } else {
      return num.toString();
    }
  },

  // 显示完整用户名
  showFullUserName(e) {
    const fullName = e.currentTarget.dataset.fullName;
    this.setData({
      showUserNameModal: true,
      fullUserName: fullName
    });
  },

  // 关闭完整用户名弹窗
  closeFullUserName() {
    this.setData({
      showUserNameModal: false
    });
  },

  // 获取相似推荐小说
  fetchSimilarNovels() {
    const app = getApp();
    const novelId = this.data.novelId;
    
    app.request(`/novels/novel-id/${novelId}/similar?limit=5`, 'GET')
      .then(res => {
        console.log('获取相似小说成功:', res);
        
        // 处理相似小说数据，适配前端需求
        const processedNovels = (res || []).map(novel => {
          return {
            id: (novel.novelId || novel.id)?.toString(),
            title: novel.title || '未知标题',
            author: novel.author || '未知作者',
            // 映射封面图片字段
            coverImage: (() => {
              const coverPath = novel.coverPath || novel.coverImage || '';
              let finalPath = coverPath.replace(/\\/g, '/');
              if (finalPath.startsWith('http')) {
                return finalPath;
              } else {
                const fileName = finalPath.replace(/^.*\//, '');
                return `${app.globalData.baseUrl}/covers/${fileName}`;
              }
            })(),
            type: novel.tags ? novel.tags.split(',')[0] : '未知',
            tags: novel.tags ? novel.tags.split(',') : [],
            formattedClick: this.formatNumber(novel.totalClick || 0),
            formattedRecommend: this.formatNumber(novel.totalRecommend || 0)
          };
        });
        
        this.setData({
          similarNovels: processedNovels
        });
      })
      .catch(err => {
        console.error('获取相似小说失败:', err);
        this.setData({
          similarNovels: []
        });
      });
  },
  
  // 点击相似小说跳转到详情页
  goToNovelDetail(e) {
    const novelId = e.currentTarget.dataset.novelId;
    wx.navigateTo({
      url: `/pages/novelDetail/novelDetail?id=${novelId}`
    });
  },
  
  // 阻止事件冒泡
  stopPropagation() {
    // 不做任何事，阻止事件冒泡
  }
})