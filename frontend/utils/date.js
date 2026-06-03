// date.js - 日期格式化工具

/**
 * 格式化日期为指定格式
 * @param {number|string|Date} date 日期对象、时间戳或日期字符串
 * @param {string} format 格式化模板，默认为 'YYYY-MM-DD HH:mm:ss'
 * @returns {string} 格式化后的日期字符串
 */
const formatDate = (date, format = 'YYYY-MM-DD HH:mm:ss') => {
  // 转换为Date对象
  const d = new Date(date);
  
  // 检查是否为有效日期
  if (isNaN(d.getTime())) {
    return '';
  }

  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const hours = String(d.getHours()).padStart(2, '0');
  const minutes = String(d.getMinutes()).padStart(2, '0');
  const seconds = String(d.getSeconds()).padStart(2, '0');

  // 替换模板中的占位符
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds);
};

/**
 * 格式化时间为相对时间（如：3分钟前，2小时前，1天前）
 * @param {number|string|Date} date 日期对象、时间戳或日期字符串
 * @returns {string} 相对时间字符串
 */
const formatRelativeTime = (date) => {
  // 转换为Date对象
  const d = new Date(date);
  
  // 检查是否为有效日期
  if (isNaN(d.getTime())) {
    return '';
  }

  const now = new Date();
  const diff = now.getTime() - d.getTime();
  
  // 转换为秒、分钟、小时、天
  const seconds = Math.floor(diff / 1000);
  const minutes = Math.floor(seconds / 60);
  const hours = Math.floor(minutes / 60);
  const days = Math.floor(hours / 24);
  const months = Math.floor(days / 30);
  const years = Math.floor(days / 365);

  if (years > 0) {
    return `${years}年前`;
  } else if (months > 0) {
    return `${months}个月前`;
  } else if (days > 0) {
    return `${days}天前`;
  } else if (hours > 0) {
    return `${hours}小时前`;
  } else if (minutes > 0) {
    return `${minutes}分钟前`;
  } else {
    return '刚刚';
  }
};

/**
 * 获取今天的日期字符串
 * @param {string} format 格式化模板，默认为 'YYYY-MM-DD'
 * @returns {string} 今天的日期字符串
 */
const getToday = (format = 'YYYY-MM-DD') => {
  return formatDate(new Date(), format);
};

/**
 * 获取昨天的日期字符串
 * @param {string} format 格式化模板，默认为 'YYYY-MM-DD'
 * @returns {string} 昨天的日期字符串
 */
const getYesterday = (format = 'YYYY-MM-DD') => {
  const yesterday = new Date();
  yesterday.setDate(yesterday.getDate() - 1);
  return formatDate(yesterday, format);
};

/**
 * 获取本周的开始和结束日期
 * @param {string} format 格式化模板，默认为 'YYYY-MM-DD'
 * @returns {object} 包含start和end属性的对象
 */
const getCurrentWeek = (format = 'YYYY-MM-DD') => {
  const now = new Date();
  const dayOfWeek = now.getDay();
  const diff = dayOfWeek === 0 ? -6 : 1 - dayOfWeek; // 计算到本周一的差值
  
  const start = new Date(now);
  start.setDate(start.getDate() + diff);
  start.setHours(0, 0, 0, 0);
  
  const end = new Date(start);
  end.setDate(end.getDate() + 6);
  end.setHours(23, 59, 59, 999);
  
  return {
    start: formatDate(start, format),
    end: formatDate(end, format)
  };
};

/**
 * 获取本月的开始和结束日期
 * @param {string} format 格式化模板，默认为 'YYYY-MM-DD'
 * @returns {object} 包含start和end属性的对象
 */
const getCurrentMonth = (format = 'YYYY-MM-DD') => {
  const now = new Date();
  const year = now.getFullYear();
  const month = now.getMonth();
  
  const start = new Date(year, month, 1);
  start.setHours(0, 0, 0, 0);
  
  const end = new Date(year, month + 1, 0);
  end.setHours(23, 59, 59, 999);
  
  return {
    start: formatDate(start, format),
    end: formatDate(end, format)
  };
};

module.exports = {
  formatDate,
  formatRelativeTime,
  getToday,
  getYesterday,
  getCurrentWeek,
  getCurrentMonth
};