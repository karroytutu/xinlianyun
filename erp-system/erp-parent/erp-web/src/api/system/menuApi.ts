import { get, post, put, del } from '@/api/http';
import type { SysMenu, CreateMenuParams, UpdateMenuParams } from '@/types/system';

/** 获取菜单树 */
export const getMenuTree = () =>
  get<SysMenu[]>('/system/menus/tree');

/** 获取当前用户菜单 */
export const getUserMenus = () =>
  get<SysMenu[]>('/system/menus/user-menus');

/** 获取菜单详情 */
export const getMenu = (id: string | number) =>
  get<SysMenu>(`/system/menus/${id}`);

/** 创建菜单 */
export const createMenu = (data: CreateMenuParams) =>
  post<SysMenu>('/system/menus', data);

/** 更新菜单 */
export const updateMenu = (id: string | number, data: UpdateMenuParams) =>
  put<SysMenu>(`/system/menus/${id}`, data);

/** 删除菜单 */
export const deleteMenu = (id: string | number) =>
  del<void>(`/system/menus/${id}`);
