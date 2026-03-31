import config from '../config/index';

/** 本地存储 Key 前缀 */
const PREFIX = 'erp_';

/** 带过期时间的存储结构 */
interface StorageData<T> {
  value: T;
  expireTime: number; // 0 表示永久，否则为过期时间戳
}

/**
 * 设置存储（支持过期时间）
 * @param key 存储 Key（不需要加前缀）
 * @param value 存储值
 * @param expireDays 过期天数，0 表示永久
 */
export function storageSet<T>(key: string, value: T, expireDays = 0): void {
  const data: StorageData<T> = {
    value,
    expireTime:
      expireDays > 0 ? Date.now() + expireDays * 24 * 60 * 60 * 1000 : 0,
  };
  try {
    wx.setStorageSync(PREFIX + key, JSON.stringify(data));
  } catch (e) {
    console.error('storageSet error:', key, e);
  }
}

/**
 * 获取存储（自动处理过期）
 * @param key 存储 Key
 * @returns 存储值，不存在或已过期返回 null
 */
export function storageGet<T>(key: string): T | null {
  try {
    const dataStr = wx.getStorageSync(PREFIX + key);
    if (!dataStr) return null;

    const data: StorageData<T> = JSON.parse(dataStr);

    // 检查是否过期
    if (data.expireTime && data.expireTime < Date.now()) {
      wx.removeStorageSync(PREFIX + key);
      return null;
    }
    return data.value;
  } catch (e) {
    console.error('storageGet error:', key, e);
    return null;
  }
}

/**
 * 移除存储
 * @param key 存储 Key
 */
export function storageRemove(key: string): void {
  try {
    wx.removeStorageSync(PREFIX + key);
  } catch (e) {
    console.error('storageRemove error:', key, e);
  }
}

/**
 * 清空所有 ERP 相关存储
 */
export function storageClear(): void {
  try {
    const res = wx.getStorageInfoSync();
    res.keys.forEach((k: string) => {
      if (k.startsWith(PREFIX)) {
        wx.removeStorageSync(k);
      }
    });
  } catch (e) {
    console.error('storageClear error:', e);
  }
}
