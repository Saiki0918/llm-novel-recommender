// config.js - 系统配置文件

// API配置
const API = {
  // 开发环境API地址
  DEV_BASE_URL: 'http://localhost:8080/api',
  // 生产环境API地址
  PROD_BASE_URL: 'https://api.example.com/api',
  // 当前使用的API地址
  BASE_URL: 'http://localhost:8080/api',
  // API超时时间（毫秒）
  TIMEOUT: 15000
};

// 主题配置
const THEME = {
  // 主色调
  PRIMARY_COLOR: '#1a73e8',
  // 辅助色
  SECONDARY_COLOR: '#5f6368',
  // 成功色
  SUCCESS_COLOR: '#34a853',
  // 警告色
  WARNING_COLOR: '#fbbc05',
  // 错误色
  ERROR_COLOR: '#ea4335',
  // 背景色
  BACKGROUND_COLOR: '#f5f5f5',
  // 卡片背景色
  CARD_BACKGROUND: '#ffffff',
  // 边框色
  BORDER_COLOR: '#e0e0e0',
  // 文本颜色
  TEXT_PRIMARY: '#333333',
  TEXT_SECONDARY: '#666666',
  TEXT_LIGHT: '#999999'
};

// 分页配置
const PAGINATION = {
  // 默认每页数量
  DEFAULT_PAGE_SIZE: 10,
  // 可选的每页数量选项
  PAGE_SIZE_OPTIONS: [10, 20, 30, 50]
};

// 存储键名配置
const STORAGE_KEYS = {
  // 用户信息
  USER_INFO: 'userInfo',
  // 登录令牌
  TOKEN: 'token',
  // 阅读历史
  READING_HISTORY: 'readingHistory',
  // 用户偏好
  USER_PREFERENCES: 'userPreferences',
  // 搜索历史
  SEARCH_HISTORY: 'searchHistory',
  // 书架
  BOOKSHELF: 'bookshelf'
};

// 正则表达式配置
const REGEX = {
  // 手机号
  PHONE: /^1[3-9]\d{9}$/,
  // 邮箱
  EMAIL: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
  // 密码（至少8位，包含字母和数字）
  PASSWORD: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,}$/
};

// 常量配置
const CONSTANTS = {
  // 最大搜索历史数量
  MAX_SEARCH_HISTORY: 10,
  // 最大阅读历史数量
  MAX_READING_HISTORY: 20,
  // 推荐数量限制
  RECOMMENDATION_LIMIT: 12,
  // 热门小说数量限制
  HOT_NOVELS_LIMIT: 6,
  // 最新小说数量限制
  NEW_NOVELS_LIMIT: 6
};

// 微信小程序配置
const WX_APP = {
  // 小程序AppID
  APPID: 'wxappid1234567890',
  // 小程序名称
  NAME: '小说智能推荐',
  // 小程序版本
  VERSION: '1.0.0',
  // 是否开启调试模式
  DEBUG: true
};

// 导出配置
module.exports = {
  API,
  THEME,
  PAGINATION,
  STORAGE_KEYS,
  REGEX,
  CONSTANTS,
  WX_APP
};