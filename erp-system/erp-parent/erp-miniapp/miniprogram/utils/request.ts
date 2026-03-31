import config from '../config/index';
import { getToken } from './auth';
import { storageRemove } from './storage';

const BASE_URL = config.apiBaseUrl;

/** 请求选项 */
interface RequestOptions {
  url: string;
  method?: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';
  data?: Record<string, any> | string;
  header?: Record<string, string>;
  showLoading?: boolean;
  loadingText?: string;
}

/** 处理 Token 过期，跳转登录页 */
function handleTokenExpired(): void {
  storageRemove('token');
  storageRemove('refresh_token');
  storageRemove('customer_info');

  const app = getApp<IAppOption>();
  if (app) {
    app.globalData.token = null;
    app.globalData.refreshToken = null;
    app.globalData.customerInfo = null;
    app.globalData.isLoggedIn = false;
  }

  wx.redirectTo({ url: '/pages/auth/login' });
}

/**
 * 统一请求封装
 */
function request<T = any>(options: RequestOptions): Promise<IApiResponse<T>> {
  const {
    url,
    method = 'GET',
    data,
    header = {},
    showLoading = true,
    loadingText = '加载中...',
  } = options;

  if (showLoading) {
    wx.showLoading({ title: loadingText, mask: true });
  }

  // 注入认证 Header
  const token = getToken();
  if (token) {
    header['Authorization'] = `Bearer ${token}`;
  }
  header['Content-Type'] = 'application/json';
  header['X-Client-Type'] = 'miniprogram';

  return new Promise((resolve, reject) => {
    wx.request({
      url: BASE_URL + url,
      method,
      data,
      header,
      timeout: config.requestTimeout,
      success(res) {
        if (showLoading) wx.hideLoading();

        const response = res.data as IApiResponse<T>;

        if (res.statusCode === 200 || res.statusCode === 201) {
          if (response.code === 200 || response.code === 100000) {
            resolve(response);
          } else if (
            response.code === 100003 || // 认证失败
            response.code === 110002 || // Token 无效
            response.code === 110003    // Token 过期
          ) {
            handleTokenExpired();
            reject(response);
          } else {
            // 业务错误，弹出提示
            wx.showToast({
              title: response.message || '请求失败',
              icon: 'none',
              duration: 2000,
            });
            reject(response);
          }
        } else if (res.statusCode === 401) {
          handleTokenExpired();
          reject(res.data);
        } else {
          if (showLoading) wx.hideLoading();
          wx.showToast({ title: '网络错误，请稍后重试', icon: 'none' });
          reject(res.data);
        }
      },
      fail(err) {
        if (showLoading) wx.hideLoading();
        wx.showToast({ title: '网络连接失败', icon: 'none' });
        reject(err);
      },
    });
  });
}

/**
 * GET 请求
 */
export function get<T = any>(
  url: string,
  params: Record<string, any> = {},
  options: Partial<RequestOptions> = {}
): Promise<IApiResponse<T>> {
  const queryString = Object.keys(params)
    .filter((key) => params[key] !== undefined && params[key] !== null)
    .map(
      (key) =>
        `${encodeURIComponent(key)}=${encodeURIComponent(String(params[key]))}`
    )
    .join('&');

  const fullUrl = queryString ? `${url}?${queryString}` : url;
  return request<T>({ ...options, url: fullUrl, method: 'GET' });
}

/**
 * POST 请求
 */
export function post<T = any>(
  url: string,
  data: Record<string, any> = {},
  options: Partial<RequestOptions> = {}
): Promise<IApiResponse<T>> {
  return request<T>({ ...options, url, method: 'POST', data });
}

/**
 * PUT 请求
 */
export function put<T = any>(
  url: string,
  data: Record<string, any> = {},
  options: Partial<RequestOptions> = {}
): Promise<IApiResponse<T>> {
  return request<T>({ ...options, url, method: 'PUT', data });
}

/**
 * PATCH 请求
 */
export function patch<T = any>(
  url: string,
  data: Record<string, any> = {},
  options: Partial<RequestOptions> = {}
): Promise<IApiResponse<T>> {
  return request<T>({ ...options, url, method: 'PATCH', data });
}

/**
 * DELETE 请求
 */
export function del<T = any>(
  url: string,
  options: Partial<RequestOptions> = {}
): Promise<IApiResponse<T>> {
  return request<T>({ ...options, url, method: 'DELETE' });
}

export default { request, get, post, put, patch, del };
