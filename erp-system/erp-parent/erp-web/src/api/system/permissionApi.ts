import { get, post, put, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  SysPermission,
  SysPermissionQuery,
  CreatePermissionParams,
  UpdatePermissionParams,
} from '@/types/system';

/** 分页查询权限列表 */
export const pagePermissions = (params: SysPermissionQuery) =>
  get<PageResult<SysPermission>>('/system/permissions', { params });

/** 查询所有权限列表 */
export const listAllPermissions = () =>
  get<SysPermission[]>('/system/permissions/all');

/** 获取权限详情 */
export const getPermission = (id: string | number) =>
  get<SysPermission>(`/system/permissions/${id}`);

/** 创建权限 */
export const createPermission = (data: CreatePermissionParams) =>
  post<SysPermission>('/system/permissions', data);

/** 更新权限 */
export const updatePermission = (id: string | number, data: UpdatePermissionParams) =>
  put<SysPermission>(`/system/permissions/${id}`, data);

/** 删除权限 */
export const deletePermission = (id: string | number) =>
  del<void>(`/system/permissions/${id}`);
