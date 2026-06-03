// settings.js
const { formatAvatarUrl } = require('../../utils/url');

Page({
  data: {
    userInfo: {},
    username: '',
    avatar: '',
    tempAvatarPath: '', // 存储临时的头像路径
    isModified: false,
    showTip: false,
    tipMessage: ''
  },

  onLoad() {
    // 延迟加载，避免渲染缓存问题
    setTimeout(() => {
      this.loadUserInfo();
    }, 100);
  },
  
  // 页面显示时重新加载用户信息，确保数据最新
  onShow() {
    // 延迟加载，避免渲染缓存问题
    setTimeout(() => {
      this.loadUserInfo();
    }, 100);
  },

  // 跳转到服务器设置页面
  goToServerSettings() {
    wx.navigateTo({
      url: '/pages/server-settings/server-settings'
    });
  },

  // 加载用户信息
  loadUserInfo() {
    const app = getApp();
    // 优先从本地存储获取最新的用户信息
    const localUserInfo = wx.getStorageSync('userInfo');
    let userInfo = localUserInfo || app.globalData.userInfo || {};
    // 更新全局用户信息
    if (localUserInfo) {
      app.globalData.userInfo = localUserInfo;
    }
    
    // 调试：打印用户信息结构
    console.log('当前用户信息:', userInfo);
    console.log('用户信息是否包含username:', 'username' in userInfo);
    console.log('用户信息是否包含nickname:', 'nickname' in userInfo);
    console.log('用户信息是否包含nickName:', 'nickName' in userInfo);
    console.log('username字段值:', userInfo.username);
    console.log('nickName字段值:', userInfo.nickName);
    console.log('nickname字段值:', userInfo.nickname);
    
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
    }
    
    // 只使用username字段作为显示名称
    let displayName = '';
    if (userInfo && userInfo.username) {
      displayName = userInfo.username;
    }
    console.log('显示名称:', displayName);
    console.log('设置前的username值:', this.data.username);
    
    this.setData({
      userInfo: userInfo,
      username: displayName,
      avatar: userInfo.avatar || ''
    });
    
    // 设置后立即打印username值，确认是否被正确设置
    console.log('设置后的username值:', this.data.username);
    console.log('界面是否应该显示:', displayName);
  },

  // 选择头像
  chooseAvatar() {
    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePaths = res.tempFilePaths;
        console.log('选择的头像:', tempFilePaths[0]);
        
        // 保存临时路径
        this.setData({
          tempAvatarPath: tempFilePaths[0],
          isModified: true
        });
        
        // 显示新头像（使用临时路径）
        this.setData({
          'userInfo.avatar': tempFilePaths[0]
        });
      },
      fail: (err) => {
        console.error('选择头像失败:', err);
      }
    });
  },

  // 用户名输入变化
  onUsernameChange(e) {
    const username = e.detail.value;
    this.setData({
      username: username,
      isModified: true
    });
  },

  // 保存设置
  saveSettings() {
    const { username, tempAvatarPath } = this.data;
    const app = getApp();
    const userId = app.globalData.userInfo?.id;
    
    console.log('进入saveSettings函数:', {
      username: username,
      tempAvatarPath: tempAvatarPath,
      userId: userId,
      tempAvatarType: typeof tempAvatarPath,
      tempAvatarLength: tempAvatarPath ? tempAvatarPath.length : 0
    });
    
    // 检查头像路径
    console.log('检查头像路径:', {
      tempAvatarPath: tempAvatarPath,
      startsWithWxfile: tempAvatarPath && tempAvatarPath.startsWith('wxfile://'),
      startsWithHttpTmp: tempAvatarPath && tempAvatarPath.startsWith('http://tmp/'),
      startsWithHttpsTmp: tempAvatarPath && tempAvatarPath.startsWith('https://tmp/'),
      shouldUpload: tempAvatarPath && (tempAvatarPath.startsWith('wxfile://') || tempAvatarPath.startsWith('http://tmp/') || tempAvatarPath.startsWith('https://tmp/'))
    });
    
    // 验证用户是否登录
    if (!userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }
    
    // 验证用户名
    if (!username.trim()) {
      wx.showToast({
        title: '用户名不能为空',
        icon: 'none'
      });
      return;
    }
    
    wx.showLoading({
      title: '保存中...'
    });
    
    // 处理头像上传
    if (tempAvatarPath && (tempAvatarPath.startsWith('wxfile://') || tempAvatarPath.startsWith('http://tmp/') || tempAvatarPath.startsWith('https://tmp/'))) {
      // 上传头像
      console.log('开始上传头像:', {
        userId: userId,
        avatarPath: tempAvatarPath,
        url: app.globalData.baseUrl + `/api/users/${userId}/avatar`
      });
      
      const uploadTask = wx.uploadFile({
        url: app.globalData.baseUrl + `/api/users/${userId}/avatar`,
        filePath: tempAvatarPath,
        name: 'file',
        header: {
          'Content-Type': 'multipart/form-data'
        },
        success: (uploadRes) => {
          console.log('头像上传成功回调:', uploadRes);
          try {
            const userRes = JSON.parse(uploadRes.data);
            console.log('解析后的用户信息:', userRes);
            this.updateUserInfo(userRes, username);
          } catch (e) {
            wx.hideLoading();
            console.error('解析响应失败:', e, uploadRes.data);
            wx.showToast({
              title: '上传失败，请重试',
              icon: 'none'
            });
          }
        },
        fail: (err) => {
          wx.hideLoading();
          console.error('头像上传失败:', err);
          wx.showToast({
            title: '头像上传失败',
            icon: 'none'
          });
        }
      });
    } else {
      // 只更新用户名
      const updateData = {
        username: username.trim()
      };
      
      app.request(`/api/users/${userId}`, 'PUT', updateData)
        .then(res => {
          this.updateUserInfo(res, username);
        })
        .catch(err => {
          wx.hideLoading();
          wx.showToast({
            title: '保存失败',
            icon: 'none'
          });
          console.error('保存设置失败:', err);
        });
    }
  },

  // 更新用户信息
  updateUserInfo(res, username) {
    wx.hideLoading();
    
    // 获取全局app实例
    const app = getApp();
    
    // 使用后端返回的完整User对象来更新用户信息
        let avatarUrl = '';
        if (res.avatarUrl) {
          // 确保URL格式正确，添加必要的斜杠
          if (res.avatarUrl.startsWith('/')) {
            avatarUrl = app.globalData.baseUrl + res.avatarUrl;
          } else {
            avatarUrl = app.globalData.baseUrl + '/' + res.avatarUrl;
          }
        } else if (res.avatar) {
          // 兼容旧的avatar字段
          avatarUrl = res.avatar;
        } else {
          avatarUrl = this.data.avatar;
        }
        
        const updatedUserInfo = {
          ...app.globalData.userInfo,
          username: username.trim(), // 优先使用前端输入的用户名
          avatar: avatarUrl,
          nickname: res.nickname || app.globalData.userInfo.nickname || app.globalData.userInfo.nickName,
          nickName: res.nickname || app.globalData.userInfo.nickname || app.globalData.userInfo.nickName
        };
    app.globalData.userInfo = updatedUserInfo;
    
    // 更新本地存储
    wx.setStorageSync('userInfo', updatedUserInfo);
    
    wx.showToast({
      title: '保存成功',
      icon: 'success'
    });
    
    // 返回上一页
    setTimeout(() => {
      wx.navigateBack();
    }, 1500);
  }
});