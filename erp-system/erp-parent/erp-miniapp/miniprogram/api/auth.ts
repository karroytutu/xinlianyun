import { post, get } from '../utils/request';

/** 微信小程序登录 */
export function wxLogin(params: { code: string }) {
  return post<{ token: string; refreshToken: string; customerInfo: ICustomerInfo }>(
    '/auth/wx-login',
    params,
    { showLoading: true, loadingText: '登录中...' }
  );
}

/** 刷新 Token */
export function refreshToken(params: { refreshToken: string }) {
  return post<{ token: string; refreshToken: string }>(
    '/auth/refresh',
    params,
    { showLoading: false }
  );
}

/** 获取当前登录客户信息 */
export function getProfile() {
  return get<ICustomerInfo>('/auth/profile');
}
