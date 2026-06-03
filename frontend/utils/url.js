// utils/url.js - URL处理工具
const app = getApp();

/**
 * 处理封面图片路径，将相对路径转换为完整的URL
 * @param {string} coverPath 封面图片路径，如 "covers\封面_1336976.jpg"
 * @returns {string} 完整的封面图片URL
 */
const formatCoverUrl = (coverPath) => {
  if (!coverPath) return '';
  
  // 将反斜杠转换为正斜杠
  const normalizedPath = coverPath.replace(/\\/g, '/');
  
  // 如果已经是完整的URL，添加时间戳清除缓存
  if (normalizedPath.startsWith('http://') || normalizedPath.startsWith('https://')) {
    // 添加时间戳参数清除缓存
    const timestamp = new Date().getTime();
    if (normalizedPath.includes('?')) {
      return normalizedPath + '&t=' + timestamp;
    } else {
      return normalizedPath + '?t=' + timestamp;
    }
  }
  
  // 提取文件名
  const fileName = normalizedPath.replace(/^.*\//, '');
  
  // 从app.globalData获取baseUrl
  const baseUrl = app.globalData.baseUrl;
  
  // 返回完整的URL
  return `${baseUrl}/covers/${fileName}`;
};

/**
 * 处理用户头像路径，将相对路径转换为完整的URL
 * @param {string} avatarPath 头像路径，如 "avatar_102.jpg"
 * @returns {string} 完整的头像URL
 */
const formatAvatarUrl = (avatarPath) => {
  if (!avatarPath) return 'https://via.placeholder.com/100?text=用户头像';
  
  // 将反斜杠转换为正斜杠
  const normalizedPath = avatarPath.replace(/\\/g, '/');
  
  // 如果已经是完整的URL，添加时间戳清除缓存
  if (normalizedPath.startsWith('http://') || normalizedPath.startsWith('https://')) {
    // 添加时间戳参数清除缓存
    const timestamp = new Date().getTime();
    if (normalizedPath.includes('?')) {
      return normalizedPath + '&t=' + timestamp;
    } else {
      return normalizedPath + '?t=' + timestamp;
    }
  }
  
  try {
    // 获取全局baseUrl
    const baseUrl = app.globalData.baseUrl;
    
    // 处理路径格式
    let finalPath = normalizedPath;
    let avatarUrl = '';
    if (finalPath.startsWith('/avatars/')) {
      // 已经是完整的相对路径
      avatarUrl = baseUrl + finalPath;
    } else if (finalPath.startsWith('avatars/')) {
      // 缺少前导斜杠
      avatarUrl = baseUrl + '/' + finalPath;
    } else {
      // 只有文件名
      avatarUrl = baseUrl + '/avatars/' + finalPath;
    }
    
    // 添加时间戳参数清除缓存
    const timestamp = new Date().getTime();
    if (avatarUrl.includes('?')) {
      return avatarUrl + '&t=' + timestamp;
    } else {
      return avatarUrl + '?t=' + timestamp;
    }
  } catch (e) {
    // 如果getApp失败（在某些环境下可能会失败），使用默认值
    const fileName = normalizedPath.replace(/^.*\//, '');
    const avatarUrl = `${app.globalData.baseUrl}/avatars/${fileName}`;
    // 添加时间戳参数清除缓存
    const timestamp = new Date().getTime();
    return avatarUrl + '?t=' + timestamp;
  }
};

module.exports = {
  formatCoverUrl,
  formatAvatarUrl
};
