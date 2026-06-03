// bookshelf.js
const app = getApp();
const { formatAvatarUrl } = require('../../utils/url');

Page({
  data: {
    isLogin: false,
    userInfo: {},
    currentTab: 'favorites', // 当前选中的标签：'favorites'收藏书架，'rated'评分过的书
    favorites: [], // 收藏的小说
    ratedBooks: [] // 评分过的小说
  },

  onLoad() {
    this.checkLoginStatus();
    this.loadBookshelf();
  },

  onShow() {
    // 页面显示时重新加载书架数据
    this.checkLoginStatus();
    this.loadBookshelf();
  },

  // 检查登录状态
  checkLoginStatus() {
    const app = getApp();
    // 双重验证：检查全局状态和本地存储
    const localUserInfo = wx.getStorageSync('userInfo');
    const localToken = wx.getStorageSync('token');
    
    // 确保使用最新的本地存储数据
    const isActuallyLogin = (app.globalData.isLogin || (localUserInfo && localToken)) && localUserInfo && localToken;
    
    // 优先使用本地存储的用户信息，确保获取最新数据
    let userInfo = localUserInfo || app.globalData.userInfo || {};
    
    // 处理用户头像路径
    if (userInfo) {
      const originalAvatar = userInfo.avatar || userInfo.avatarUrl || userInfo.avatar_url;
      console.log('原始头像URL:', originalAvatar);
      
      const formattedAvatar = formatAvatarUrl(originalAvatar);
      console.log('处理后头像URL:', formattedAvatar);
      
      userInfo = {
        ...userInfo,
        avatar: formattedAvatar
      };
    } else {
      // 如果没有用户信息，设置默认值
      userInfo = {
        username: '未登录',
        avatar: 'https://via.placeholder.com/100?text=点击登录'
      };
    }
    
    this.setData({
      isLogin: isActuallyLogin,
      userInfo: userInfo
    });
    
    console.log('登录状态检查:', {
      globalIsLogin: app.globalData.isLogin,
      hasLocalUserInfo: !!localUserInfo,
      hasLocalToken: !!localToken,
      finalIsLogin: isActuallyLogin,
      userInfo: userInfo
    });
  },

  // 切换标签
  switchTab(e) {
    const tab = e.currentTarget.dataset.tab;
    this.setData({
      currentTab: tab
    });
  },

  // 加载书架数据
  loadBookshelf() {
    this.loadFavorites();
    this.loadRatedBooks();
  },

  // 加载收藏的小说
  loadFavorites() {
    const app = getApp();
    
    // 检查是否登录
    if (!this.data.isLogin) {
      // 未登录时，清空收藏列表
      this.setData({
        favorites: []
      });
      return;
    }
    
    const userId = app.globalData.userInfo?.id;
    
    // 首先使用本地存储的收藏数据作为快速展示
    const localFavorites = wx.getStorageSync('favorites') || [];
    // 处理本地存储的收藏数据，确保封面图片路径正确
    const processedLocalFavorites = localFavorites.map(item => ({
      ...item,
      coverImage: this.getCorrectCoverImage(item)
    }));
    console.log('处理后的本地收藏数据:', processedLocalFavorites);
    
    // 设置本地数据作为初步显示
    this.setData({
      favorites: processedLocalFavorites
    });
    
    // 然后异步调用API获取最新的收藏数据
    app.request(`/api/favorites/user/${parseInt(userId)}`, 'GET')
      .then(res => {
        console.log('获取收藏的小说API响应:', res);
        let apiFavorites = [];
        
        if (Array.isArray(res)) {
          apiFavorites = res;
        }
        
        // 处理API返回的收藏小说数据
        const processedApiFavorites = [];
        
        // 为每个收藏的小说获取详细信息
        const fetchNovelDetails = apiFavorites.map((fav) => {
          return new Promise((resolve) => {
            app.request(`/novels/novel-id/${fav.novelId}`, 'GET')
              .then((novelRes) => {
                console.log('获取小说详情:', fav.novelId, novelRes);
                // 检查novelRes是否存在
                if (novelRes) {
                  processedApiFavorites.push({
                    id: fav.novelId,
                    title: novelRes.title || '未知标题',
                    author: novelRes.author || '未知作者',
                    coverImage: this.getCorrectCoverImage(novelRes),
                    type: novelRes.tags ? novelRes.tags.split(',')[0] : '未知'
                  });
                } else {
                  // 小说详情不存在，使用默认值
                  processedApiFavorites.push({
                    id: fav.novelId,
                    title: '未知标题',
                    author: '未知作者',
                    coverImage: this.getCorrectCoverImage({}),
                    type: '未知'
                  });
                }
                resolve();
              })
              .catch((err) => {
                console.error('获取小说详情失败:', fav.novelId, err);
                // 使用默认值
                processedApiFavorites.push({
                  id: fav.novelId,
                  title: '未知标题',
                  author: '未知作者',
                  coverImage: this.getCorrectCoverImage({}),
                  type: '未知'
                });
                resolve();
              });
          });
        });
        
        // 等待所有小说详情获取完成
        Promise.all(fetchNovelDetails)
          .then(() => {
            console.log('处理后的收藏数据:', processedApiFavorites);
            
            // 更新本地存储以保持同步
            wx.setStorageSync('favorites', processedApiFavorites);
            
            this.setData({
              favorites: processedApiFavorites
            });
            
            console.log('最终收藏数据:', processedApiFavorites);
          });
      })
      .catch(err => {
        console.error('获取收藏的小说API失败:', err);
        
        // API失败时，仍然使用处理后的本地数据
        this.setData({
          favorites: processedLocalFavorites
        });
      });
  },

  // 加载评分过的小说
  loadRatedBooks() {
    const app = getApp();
    
    // 检查是否登录
    if (!this.data.isLogin) {
      // 未登录时，清空评分列表
      this.setData({
        ratedBooks: []
      });
      return;
    }
    
    const userId = app.globalData.userInfo?.id;
    
    console.log('当前用户ID:', userId);
    
    // 调用API获取评分过的小说
    app.request(`/reviews/user/${userId}`, 'GET')
      .then(res => {
        console.log('获取评分过的小说:', res);
        let ratedReviews = [];
        
        if (Array.isArray(res)) {
          ratedReviews = res;
        }
        
        // 处理评分过的小说数据，参考收藏的实现方式
        const processedRatedBooks = [];
        
        // 为每个评分过的小说获取详细信息
        const fetchNovelDetails = ratedReviews.map((review) => {
          return new Promise((resolve) => {
            const novelId = review.novelId || review.id;
            if (!novelId) {
              resolve();
              return;
            }
            
            app.request(`/novels/novel-id/${novelId}`, 'GET')
              .then((novelRes) => {
                console.log('获取小说详情:', novelId, novelRes);
                // 检查novelRes是否存在
                if (novelRes) {
                  processedRatedBooks.push({
                    id: novelId,
                    reviewId: review.id, // 保存评论ID用于删除操作
                    title: novelRes.title || '未知标题',
                    author: novelRes.author || '未知作者',
                    coverImage: this.getCorrectCoverImage(novelRes),
                    type: novelRes.tags ? novelRes.tags.split(',')[0] : '未知',
                    userRating: review.rating || 0,
                    comment: review.comment || '', // 添加评论内容
                    ratingDate: review.ratedAt || review.createdAt || ''
                  });
                } else {
                  // 小说详情不存在，使用默认值
                  processedRatedBooks.push({
                    id: novelId,
                    reviewId: review.id,
                    title: '未知标题',
                    author: '未知作者',
                    coverImage: this.getCorrectCoverImage({}),
                    type: '未知',
                    userRating: review.rating || 0,
                    comment: review.comment || '',
                    ratingDate: review.ratedAt || review.createdAt || ''
                  });
                }
                resolve();
              })
              .catch((err) => {
                console.error('获取小说详情失败:', novelId, err);
                // 使用默认值
                processedRatedBooks.push({
                  id: novelId,
                  reviewId: review.id,
                  title: '未知标题',
                  author: '未知作者',
                  coverImage: this.getCorrectCoverImage({}),
                  type: '未知',
                  userRating: review.rating || 0,
                  comment: review.comment || '',
                  ratingDate: review.ratedAt || review.createdAt || ''
                });
                resolve();
              });
          });
        });
        
        // 等待所有小说详情获取完成
        Promise.all(fetchNovelDetails)
          .then(() => {
            console.log('处理后的评分过的小说:', processedRatedBooks);
            
            this.setData({
              ratedBooks: processedRatedBooks
            });
          });
      })
      .catch(err => {
        console.error('获取评分过的小说失败:', err);
        
        // API调用失败时，使用空数组
        this.setData({
          ratedBooks: []
        });
      });
  },

  // 跳转到小说详情页
  goToNovelDetail(e) {
    const novelId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/novelDetail/novelDetail?id=${novelId}`
    });
  },

  // 跳转到个人中心
  goToUserCenter() {
    console.log('点击用户信息区域，当前登录状态:', this.data.isLogin);
    console.log('用户信息:', this.data.userInfo);
    
    if (!this.data.isLogin) {
      console.log('未登录，跳转到测试登录页面');
      wx.navigateTo({
        url: '/pages/test-login/test-login'
      });
    } else {
      console.log('已登录，跳转到个人中心');
      wx.navigateTo({
        url: '/pages/user/user'
      });
    }
  },

  // 预览头像
  previewAvatar(e) {
    e.stopPropagation(); // 阻止事件冒泡
    if (this.data.isLogin && this.data.userInfo.avatar) {
      wx.previewImage({
        urls: [this.data.userInfo.avatar],
        current: this.data.userInfo.avatar
      });
    }
  },

  // 跳转到登录页面
  goToLogin() {
    if (!this.data.isLogin) {
      wx.navigateTo({
        url: '/pages/test-login/test-login'
      });
    } else {
      wx.navigateTo({
        url: '/pages/user/user'
      });
    }
  },

  // 跳转到个人中心页面
  goToSettings() {
    if (this.data.isLogin) {
      wx.navigateTo({
        url: '/pages/user/user'
      });
    } else {
      wx.navigateTo({
        url: '/pages/test-login/test-login'
      });
    }
  },

  // 删除评论
  deleteComment(e) {
    const reviewId = e.currentTarget.dataset.reviewId;
    
    if (!reviewId) {
      wx.showToast({
        title: '评论ID不存在',
        icon: 'none'
      });
      return;
    }
    
    wx.showModal({
      title: '确认删除',
      content: '确定要删除这条评论吗？',
      success: (res) => {
        if (res.confirm) {
          const app = getApp();
          
          // 调用API删除评论
          app.request(`/reviews/${reviewId}`, 'DELETE')
            .then(res => {
              console.log('删除评论成功:', res);
              
              wx.showToast({
                title: '删除成功',
                icon: 'success'
              });
              
              // 重新加载评分过的书列表
              this.loadRatedBooks();
            })
            .catch(err => {
              console.error('删除评论失败:', err);
              
              wx.showToast({
                title: '删除失败，请重试',
                icon: 'none'
              });
            });
        }
      }
    });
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
        // 处理反斜杠
        let finalPath = path.replace(/\\/g, '/');
        
        // 检查是否已经是完整的URL
        if (finalPath.startsWith('http://') || finalPath.startsWith('https://')) {
          return finalPath;
        }
        
        // 不是完整URL，提取文件名并返回完整的URL
        const fileName = finalPath.replace(/^.*\//, '');
        return `${app.globalData.baseUrl}/covers/${fileName}`;
      }
    }
    // 如果没有封面图片，返回默认图片URL
    return 'https://via.placeholder.com/120x180?text=小说封面';
  },


})