import { get, post, put, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  SysRole,
  SysRoleQuery,
  CreateRoleParams,
  UpdateRoleParams,
} from '@/types/system';

/** 分页查询角色列表 */
export const pageRoles = (params: SysRoleQuery) =>
  get<PageResult<SysRole>>('/system/roles', { params });

/** 查询所有角色列表 */
export const listAllRoles = () =>
  get<SysRole[]>('/system/roles/all');

/** 获取角色详情 */
export const getRole = (id: string | number) =>
  get<SysRole>(`/system/roles/${id}`);

/** 创建角色 */
export const createRole = (data: CreateRoleParams) =>
  post<SysRole>('/system/roles', data);

/** 更新角色 */
export const updateRole = (id: string | number, data: UpdateRoleParams) =>
  put<SysRole>(`/system/roles/${id}`, data);

/** 删除角色 */
export const deleteRole = (id: string | number) =>
  del<void>(`/system/roles/${id}`);

/** 分配角色权限 */
export const assignPermissions = (id: string | number, permissionIds: (string | number)[]) =>
  put<void>(`/system/roles/${id}/permissions`, { permissionIds });
