// server-settings.js
Page({
  data: {
    currentBaseUrl: '',
    ipAddress: '',
    testing: false,
    testResult: null,
    presetIps: [
      { name: 'localhost (本地开发)', value: 'localhost' },
      { name: '127.0.0.1 (本地回环)', value: '127.0.0.1' },
      { name: '0.0.0.0 (所有接口)', value: '0.0.0.0' }
    ]
  },

  onLoad() {
    this.loadCurrentSettings();
  },

  // 加载当前设置
  loadCurrentSettings() {
    const app = getApp();
    const currentBaseUrl = app.globalData.baseUrl;
    
    // 从当前baseUrl中提取IP地址
    let ipAddress = '';
    const match = currentBaseUrl.match(/http:\/\/([^:/]+)/);
    if (match) {
      ipAddress = match[1];
    }
    
    this.setData({
      currentBaseUrl: currentBaseUrl,
      ipAddress: ipAddress
    });
  },

  // 选择预设IP
  selectPresetIp(e) {
    const ip = e.currentTarget.dataset.ip;
    this.setData({
      ipAddress: ip,
      testResult: null
    });
  },

  // IP地址输入变化
  onIpChange(e) {
    this.setData({
      ipAddress: e.detail.value,
      testResult: null
    });
  },

  // 使用localhost
  useLocalhost() {
    this.setData({
      ipAddress: 'localhost',
      testResult: null
    });
  },

  // 保存设置
  saveSettings() {
    const { ipAddress } = this.data;
    
    if (!ipAddress.trim()) {
      wx.showToast({
        title: '请输入IP地址',
        icon: 'none'
      });
      return;
    }
    
    const newBaseUrl = `http://${ipAddress}:8080`;
    const app = getApp();
    
    // 保存到全局数据
    app.globalData.baseUrl = newBaseUrl;
    
    // 保存到本地存储
    wx.setStorageSync('baseUrl', newBaseUrl);
    
    wx.showToast({
      title: '保存成功',
      icon: 'success',
      duration: 1500
    });
    
    // 更新当前显示
    this.setData({
      currentBaseUrl: newBaseUrl,
      testResult: null
    });
    
    // 延迟返回
    setTimeout(() => {
      wx.navigateBack();
    }, 1500);
  },

  // 测试连接
  testConnection() {
    const { ipAddress } = this.data;
    
    if (!ipAddress.trim()) {
      wx.showToast({
        title: '请输入IP地址',
        icon: 'none'
      });
      return;
    }
    
    const testUrl = `http://${ipAddress}:8080`;
    
    this.setData({
      testing: true,
      testResult: null
    });
    
    // 测试连接（调用一个简单的API）
    wx.request({
      url: `${testUrl}/api/recommendations/popular`,
      method: 'GET',
      timeout: 5000,
      success: (res) => {
        this.setData({
          testing: false,
          testResult: {
            success: true,
            message: `✅ 连接成功！\n可以正常访问 ${testUrl}`
          }
        });
      },
      fail: (err) => {
        console.error('连接测试失败:', err);
        this.setData({
          testing: false,
          testResult: {
            success: false,
            message: `❌ 连接失败！\n\n请检查：\n1. 后端服务是否已启动\n2. IP地址是否正确\n3. 手机和电脑是否在同一网络\n\n错误信息：${err.errMsg || '未知错误'}`
          }
        });
      }
    });
  }
});
