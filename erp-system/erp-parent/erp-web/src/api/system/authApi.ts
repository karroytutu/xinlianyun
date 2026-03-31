import { get, post } from '@/api/http';
import type { LoginParams, LoginResult, UserInfo } from '@/types/system';

/** 用户登录 */
export const login = (params: LoginParams) =>
  post<LoginResult>('/system/auth/login', params);

/** 用户登出 */
export const logout = () =>
  post<void>('/system/auth/logout');

/** 刷新Token */
export const refreshToken = () =>
  post<{ accessToken: string; refreshToken: string }>('/system/auth/refresh');

/** 获取当前用户信息 */
export const getUserInfo = () =>
  get<UserInfo>('/system/auth/user-info');
