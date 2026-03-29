/**
 * 本地存储工具类
 * 封装localStorage和sessionStorage操作
 */

const TOKEN_KEY = 'erp_token';
const USER_INFO_KEY = 'erp_user_info';

// Token存储
export const getToken = (): string | null => {
  return localStorage.getItem(TOKEN_KEY);
};

export const setToken = (token: string): void => {
  localStorage.setItem(TOKEN_KEY, token);
};

export const removeToken = (): void => {
  localStorage.removeItem(TOKEN_KEY);
};

// 用户信息存储
export const getUserInfo = <T>(): T | null => {
  const data = localStorage.getItem(USER_INFO_KEY);
  if (data) {
    try {
      return JSON.parse(data) as T;
    } catch {
      return null;
    }
  }
  return null;
};

export const setUserInfo = <T>(userInfo: T): void => {
  localStorage.setItem(USER_INFO_KEY, JSON.stringify(userInfo));
};

export const removeUserInfo = (): void => {
  localStorage.removeItem(USER_INFO_KEY);
};

// 清除所有认证相关数据
export const clearAuthStorage = (): void => {
  removeToken();
  removeUserInfo();
};

// 通用localStorage操作
export const storage = {
  get: <T>(key: string): T | null => {
    const data = localStorage.getItem(key);
    if (data) {
      try {
        return JSON.parse(data) as T;
      } catch {
        return data as unknown as T;
      }
    }
    return null;
  },
  set: <T>(key: string, value: T): void => {
    if (typeof value === 'string') {
      localStorage.setItem(key, value);
    } else {
      localStorage.setItem(key, JSON.stringify(value));
    }
  },
  remove: (key: string): void => {
    localStorage.removeItem(key);
  },
  clear: (): void => {
    localStorage.clear();
  },
};

// 通用sessionStorage操作
export const sessionStorage = {
  get: <T>(key: string): T | null => {
    const data = window.sessionStorage.getItem(key);
    if (data) {
      try {
        return JSON.parse(data) as T;
      } catch {
        return data as unknown as T;
      }
    }
    return null;
  },
  set: <T>(key: string, value: T): void => {
    if (typeof value === 'string') {
      window.sessionStorage.setItem(key, value);
    } else {
      window.sessionStorage.setItem(key, JSON.stringify(value));
    }
  },
  remove: (key: string): void => {
    window.sessionStorage.removeItem(key);
  },
  clear: (): void => {
    window.sessionStorage.clear();
  },
};
