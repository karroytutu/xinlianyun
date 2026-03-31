import config from '../config/index';
import { storageGet, storageSet, storageRemove } from './storage';

const TOKEN_KEY = config.tokenKey.replace('erp_', '');
const REFRESH_TOKEN_KEY = config.refreshTokenKey.replace('erp_', '');
const CUSTOMER_INFO_KEY = config.customerInfoKey.replace('erp_', '');

/**
 * 获取 Token
 */
export function getToken(): string | null {
  return storageGet<string>(TOKEN_KEY);
}

/**
 * 保存 Token（C端 Token 有效期 7 天）
 */
export function setToken(token: string): void {
  storageSet(TOKEN_KEY, token, 7);
}

/**
 * 移除 Token
 */
export function removeToken(): void {
  storageRemove(TOKEN_KEY);
}

/**
 * 获取刷新 Token
 */
export function getRefreshToken(): string | null {
  return storageGet<string>(REFRESH_TOKEN_KEY);
}

/**
 * 保存刷新 Token（30 天有效）
 */
export function setRefreshToken(token: string): void {
  storageSet(REFRESH_TOKEN_KEY, token, 30);
}

/**
 * 移除刷新 Token
 */
export function removeRefreshToken(): void {
  storageRemove(REFRESH_TOKEN_KEY);
}

/**
 * 获取客户信息（7 天有效）
 */
export function getCustomerInfo(): ICustomerInfo | null {
  return storageGet<ICustomerInfo>(CUSTOMER_INFO_KEY);
}

/**
 * 保存客户信息
 */
export function setCustomerInfo(info: ICustomerInfo): void {
  storageSet(CUSTOMER_INFO_KEY, info, 7);
}

/**
 * 移除客户信息
 */
export function removeCustomerInfo(): void {
  storageRemove(CUSTOMER_INFO_KEY);
}

/**
 * 判断是否已登录
 */
export function isLoggedIn(): boolean {
  const token = getToken();
  const customerInfo = getCustomerInfo();
  return !!(token && customerInfo);
}

/**
 * 退出登录（清除所有认证信息）
 */
export function logout(): void {
  removeToken();
  removeRefreshToken();
  removeCustomerInfo();

  // 同步清除全局数据
  const app = getApp<IAppOption>();
  if (app) {
    app.globalData.token = null;
    app.globalData.refreshToken = null;
    app.globalData.customerInfo = null;
    app.globalData.isLoggedIn = false;
  }
}
