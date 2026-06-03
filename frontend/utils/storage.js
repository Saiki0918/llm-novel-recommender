// storage.js - 本地存储工具

/**
 * 存储数据到本地
 * @param {string} key 存储的键名
 * @param {any} data 存储的数据
 * @returns {boolean} 存储是否成功
 */
const setStorage = (key, data) => {
  try {
    const jsonData = JSON.stringify(data);
    wx.setStorageSync(key, jsonData);
    return true;
  } catch (error) {
    console.error('存储数据失败:', error);
    return false;
  }
};

/**
 * 从本地获取数据
 * @param {string} key 存储的键名
 * @param {any} defaultValue 默认值，当获取失败或数据不存在时返回
 * @returns {any} 返回获取的数据或默认值
 */
const getStorage = (key, defaultValue = null) => {
  try {
    const jsonData = wx.getStorageSync(key);
    if (jsonData) {
      return JSON.parse(jsonData);
    }
    return defaultValue;
  } catch (error) {
    console.error('获取数据失败:', error);
    return defaultValue;
  }
};

/**
 * 从本地移除指定键名的数据
 * @param {string} key 存储的键名
 * @returns {boolean} 移除是否成功
 */
const removeStorage = (key) => {
  try {
    wx.removeStorageSync(key);
    return true;
  } catch (error) {
    console.error('移除数据失败:', error);
    return false;
  }
};

/**
 * 清空本地存储的数据
 * @returns {boolean} 清空是否成功
 */
const clearStorage = () => {
  try {
    wx.clearStorageSync();
    return true;
  } catch (error) {
    console.error('清空数据失败:', error);
    return false;
  }
};

/**
 * 存储用户信息到本地
 * @param {object} userInfo 用户信息
 * @returns {boolean} 存储是否成功
 */
const setUserInfo = (userInfo) => {
  return setStorage('userInfo', userInfo);
};

/**
 * 从本地获取用户信息
 * @returns {object|null} 返回用户信息或null
 */
const getUserInfo = () => {
  return getStorage('userInfo', null);
};

/**
 * 存储token到本地
 * @param {string} token 用户token
 * @returns {boolean} 存储是否成功
 */
const setToken = (token) => {
  return setStorage('token', token);
};

/**
 * 从本地获取token
 * @returns {string|null} 返回token或null
 */
const getToken = () => {
  return getStorage('token', null);
};

/**
 * 存储阅读历史到本地
 * @param {object} novel 小说信息
 * @param {number} maxLength 最大存储数量，默认20
 * @returns {boolean} 存储是否成功
 */
const addReadingHistory = (novel, maxLength = 20) => {
  try {
    // 获取现有阅读历史
    let history = getStorage('readingHistory', []);
    
    // 检查是否已存在该小说
    const existingIndex = history.findIndex(item => item.id === novel.id);
    if (existingIndex !== -1) {
      // 如果存在，移除旧记录
      history.splice(existingIndex, 1);
    }
    
    // 添加到历史记录开头
    history.unshift({
      ...novel,
      readTime: new Date().getTime()
    });
    
    // 限制历史记录数量
    if (history.length > maxLength) {
      history = history.slice(0, maxLength);
    }
    
    // 存储更新后的历史记录
    return setStorage('readingHistory', history);
  } catch (error) {
    console.error('添加阅读历史失败:', error);
    return false;
  }
};

/**
 * 从本地获取阅读历史
 * @returns {array} 返回阅读历史列表
 */
const getReadingHistory = () => {
  return getStorage('readingHistory', []);
};

/**
 * 清空阅读历史
 * @returns {boolean} 清空是否成功
 */
const clearReadingHistory = () => {
  return removeStorage('readingHistory');
};

module.exports = {
  setStorage,
  getStorage,
  removeStorage,
  clearStorage,
  setUserInfo,
  getUserInfo,
  setToken,
  getToken,
  addReadingHistory,
  getReadingHistory,
  clearReadingHistory
};