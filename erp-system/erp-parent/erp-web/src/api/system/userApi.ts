import { get, post, put, patch, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  SysUser,
  SysUserQuery,
  CreateUserParams,
  UpdateUserParams,
  ResetPasswordParams,
  ChangePasswordParams,
} from '@/types/system';

/** 分页查询用户列表 */
export const pageUsers = (params: SysUserQuery) =>
  get<PageResult<SysUser>>('/system/users', { params });

/** 获取用户详情 */
export const getUser = (id: string | number) =>
  get<SysUser>(`/system/users/${id}`);

/** 创建用户 */
export const createUser = (data: CreateUserParams) =>
  post<SysUser>('/system/users', data);

/** 更新用户 */
export const updateUser = (id: string | number, data: UpdateUserParams) =>
  put<SysUser>(`/system/users/${id}`, data);

/** 删除用户 */
export const deleteUser = (id: string | number) =>
  del<void>(`/system/users/${id}`);

/** 更新用户状态 */
export const updateUserStatus = (id: string | number, status: number) =>
  patch<void>(`/system/users/${id}/status`, { status });

/** 重置用户密码 */
export const resetPassword = (id: string | number, data: ResetPasswordParams) =>
  patch<void>(`/system/users/${id}/password/reset`, data);

/** 修改当前用户密码 */
export const changePassword = (data: ChangePasswordParams) =>
  patch<void>('/system/users/password/change', data);
