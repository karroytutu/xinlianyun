/**
 * 系统管理类型定义
 * 包含用户、角色、权限、菜单、日志等类型
 */

import type { PageParams } from './api';
import type { BaseEntity, StatusType, DataScope, MenuType, PermissionType } from './common';

// ==================== 登录认证 ====================

/** 登录参数 */
export interface LoginParams {
  /** 用户名 */
  username: string;
  /** 密码 */
  password: string;
  /** 验证码 */
  captcha?: string;
  /** 验证码Key */
  captchaKey?: string;
}

/** 登录结果 */
export interface LoginResult {
  /** 访问令牌 */
  accessToken: string;
  /** 刷新令牌 */
  refreshToken: string;
  /** 令牌类型 */
  tokenType: string;
  /** 过期时间（秒） */
  expiresIn: number;
}

/** 用户信息 */
export interface UserInfo {
  /** 用户ID */
  id: string;
  /** 用户名 */
  username: string;
  /** 真实姓名 */
  realName: string;
  /** 头像URL */
  avatar?: string;
  /** 手机号 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 组织ID */
  orgId?: string;
  /** 组织名称 */
  orgName?: string;
  /** 角色列表 */
  roles: string[];
  /** 权限列表 */
  permissions: string[];
}

/**
 * 系统用户实体
 */
export interface SysUser extends BaseEntity {
  /** 用户名 */
  username: string;
  /** 密码（BCrypt加密） */
  password?: string;
  /** 真实姓名 */
  realName: string;
  /** 手机号 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 头像URL */
  avatar?: string;
  /** 组织ID */
  orgId?: string;
  /** 组织名称 */
  orgName?: string;
  /** 状态：1-启用 0-禁用 */
  status: StatusType;
  /** 最后登录时间 */
  lastLoginAt?: string;
  /** 最后登录IP */
  lastLoginIp?: string;
  /** 密码更新时间 */
  pwdUpdatedAt?: string;
  /** 备注 */
  remark?: string;
}

/**
 * 用户查询参数
 */
export interface SysUserQuery extends PageParams {
  /** 用户名 */
  username?: string;
  /** 真实姓名 */
  realName?: string;
  /** 手机号 */
  phone?: string;
  /** 组织ID */
  orgId?: string;
  /** 状态 */
  status?: StatusType;
  /** 创建时间开始 */
  createdAtStart?: string;
  /** 创建时间结束 */
  createdAtEnd?: string;
}

/**
 * 创建用户参数
 */
export interface CreateUserParams {
  /** 用户名 */
  username: string;
  /** 密码 */
  password: string;
  /** 真实姓名 */
  realName: string;
  /** 手机号 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 组织ID */
  orgId?: string;
  /** 角色ID列表 */
  roleIds?: string[];
  /** 备注 */
  remark?: string;
}

/**
 * 更新用户参数
 */
export interface UpdateUserParams {
  /** 用户ID */
  id: string;
  /** 真实姓名 */
  realName?: string;
  /** 手机号 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 组织ID */
  orgId?: string;
  /** 角色ID列表 */
  roleIds?: string[];
  /** 状态 */
  status?: StatusType;
  /** 备注 */
  remark?: string;
  /** 版本号 */
  version: number;
}

/**
 * 修改密码参数
 */
export interface ChangePasswordParams {
  /** 旧密码 */
  oldPassword: string;
  /** 新密码 */
  newPassword: string;
  /** 确认密码 */
  confirmPassword: string;
}

/**
 * 重置密码参数
 */
export interface ResetPasswordParams {
  /** 用户ID */
  userId: string;
  /** 新密码 */
  newPassword: string;
}

/**
 * 系统角色实体
 */
export interface SysRole extends BaseEntity {
  /** 角色编码 */
  roleCode: string;
  /** 角色名称 */
  roleName: string;
  /** 数据权限：1-全部 2-本组织 3-本人 */
  dataScope: DataScope;
  /** 排序号 */
  sortOrder: number;
  /** 状态：1-启用 0-禁用 */
  status: StatusType;
  /** 备注 */
  remark?: string;
}

/**
 * 角色查询参数
 */
export interface SysRoleQuery extends PageParams {
  /** 角色编码 */
  roleCode?: string;
  /** 角色名称 */
  roleName?: string;
  /** 状态 */
  status?: StatusType;
}

/**
 * 创建角色参数
 */
export interface CreateRoleParams {
  /** 角色编码 */
  roleCode: string;
  /** 角色名称 */
  roleName: string;
  /** 数据权限 */
  dataScope: DataScope;
  /** 排序号 */
  sortOrder?: number;
  /** 权限ID列表 */
  permissionIds?: string[];
  /** 备注 */
  remark?: string;
}

/**
 * 更新角色参数
 */
export interface UpdateRoleParams {
  /** 角色ID */
  id: string;
  /** 角色名称 */
  roleName?: string;
  /** 数据权限 */
  dataScope?: DataScope;
  /** 排序号 */
  sortOrder?: number;
  /** 权限ID列表 */
  permissionIds?: string[];
  /** 状态 */
  status?: StatusType;
  /** 备注 */
  remark?: string;
  /** 版本号 */
  version: number;
}

/**
 * 系统权限实体
 */
export interface SysPermission extends BaseEntity {
  /** 权限编码 */
  permissionCode: string;
  /** 权限名称 */
  permissionName: string;
  /** 权限类型：1-菜单 2-按钮 3-API */
  permissionType: PermissionType;
  /** 父权限ID */
  parentId?: string;
  /** 关联菜单ID */
  menuId?: string;
  /** API路径 */
  apiPath?: string;
  /** 排序号 */
  sortOrder: number;
  /** 状态：1-启用 0-禁用 */
  status: StatusType;
  /** 备注 */
  remark?: string;
}

/**
 * 权限查询参数
 */
export interface SysPermissionQuery extends PageParams {
  /** 权限编码 */
  permissionCode?: string;
  /** 权限名称 */
  permissionName?: string;
  /** 权限类型 */
  permissionType?: PermissionType;
  /** 父权限ID */
  parentId?: string;
  /** 状态 */
  status?: StatusType;
}

/**
 * 系统菜单实体
 */
export interface SysMenu extends BaseEntity {
  /** 菜单名称 */
  menuName: string;
  /** 菜单编码 */
  menuCode: string;
  /** 父菜单ID */
  parentId?: string;
  /** 菜单类型：1-目录 2-菜单 3-按钮 */
  menuType: MenuType;
  /** 路由路径 */
  path?: string;
  /** 组件路径 */
  component?: string;
  /** 图标名称 */
  icon?: string;
  /** 排序号 */
  sortOrder: number;
  /** 是否可见：1-是 0-否 */
  visible: number;
  /** 状态：1-启用 0-禁用 */
  status: StatusType;
  /** 关联权限编码 */
  permissionCode?: string;
  /** 是否外链：1-是 0-否 */
  isExternal: number;
  /** 是否缓存：1-是 0-否 */
  isCached: number;
  /** 备注 */
  remark?: string;
}

/**
 * 菜单树节点
 */
export interface MenuTreeNode extends SysMenu {
  /** 子菜单列表 */
  children?: MenuTreeNode[];
}

/**
 * 菜单查询参数
 */
export interface SysMenuQuery {
  /** 菜单名称 */
  menuName?: string;
  /** 菜单编码 */
  menuCode?: string;
  /** 父菜单ID */
  parentId?: string;
  /** 菜单类型 */
  menuType?: MenuType;
  /** 状态 */
  status?: StatusType;
  /** 是否可见 */
  visible?: number;
}

/**
 * 操作日志实体
 */
export interface SysLog extends BaseEntity {
  /** 链路追踪ID */
  traceId?: string;
  /** 操作用户ID */
  userId: string;
  /** 操作用户名 */
  username?: string;
  /** 操作类型 */
  operationType: string;
  /** 操作描述 */
  operationDesc?: string;
  /** 请求方法 */
  requestMethod?: string;
  /** 请求URL */
  requestUrl?: string;
  /** 请求参数 */
  requestParams?: string;
  /** 响应结果 */
  responseResult?: string;
  /** 操作IP */
  ip?: string;
  /** 用户代理 */
  userAgent?: string;
  /** 执行时长（毫秒） */
  executeTime?: number;
  /** 操作状态：1-成功 0-失败 */
  status: number;
  /** 错误信息 */
  errorMsg?: string;
}

/**
 * 日志查询参数
 */
export interface SysLogQuery extends PageParams {
  /** 操作用户名 */
  username?: string;
  /** 操作类型 */
  operationType?: string;
  /** 请求方法 */
  requestMethod?: string;
  /** 请求URL */
  requestUrl?: string;
  /** 操作状态 */
  status?: number;
  /** 操作时间开始 */
  createdAtStart?: string;
  /** 操作时间结束 */
  createdAtEnd?: string;
}

/**
 * 用户角色关联
 */
export interface SysUserRole {
  /** 用户ID */
  userId: string;
  /** 角色ID */
  roleId: string;
}

/**
 * 角色权限关联
 */
export interface SysRolePermission {
  /** 角色ID */
  roleId: string;
  /** 权限ID */
  permissionId: string;
}

/**
 * 操作类型枚举
 */
export enum OperationType {
  /** 登录 */
  LOGIN = 'LOGIN',
  /** 登出 */
  LOGOUT = 'LOGOUT',
  /** 新增 */
  CREATE = 'CREATE',
  /** 修改 */
  UPDATE = 'UPDATE',
  /** 删除 */
  DELETE = 'DELETE',
  /** 导出 */
  EXPORT = 'EXPORT',
  /** 导入 */
  IMPORT = 'IMPORT',
}

/**
 * 用户详细信息（含角色和权限）
 */
export interface SysUserDetail extends SysUser {
  /** 角色列表 */
  roles: SysRole[];
  /** 权限编码列表 */
  permissions: string[];
}

/**
 * 创建菜单参数
 */
export interface CreateMenuParams {
  /** 菜单名称 */
  menuName: string;
  /** 菜单编码 */
  menuCode: string;
  /** 父菜单ID */
  parentId?: string;
  /** 菜单类型：1-目录 2-菜单 3-按钮 */
  menuType: MenuType;
  /** 路由路径 */
  path?: string;
  /** 组件路径 */
  component?: string;
  /** 图标名称 */
  icon?: string;
  /** 排序号 */
  sortOrder?: number;
  /** 是否可见：1-是 0-否 */
  visible?: number;
  /** 状态：1-启用 0-禁用 */
  status?: StatusType;
  /** 关联权限编码 */
  permissionCode?: string;
  /** 是否外链：1-是 0-否 */
  isExternal?: number;
  /** 是否缓存：1-是 0-否 */
  isCached?: number;
  /** 备注 */
  remark?: string;
}

/**
 * 更新菜单参数
 */
export interface UpdateMenuParams extends Partial<CreateMenuParams> {
  /** 菜单ID */
  id: string;
  /** 版本号 */
  version: number;
}

/**
 * 创建权限参数
 */
export interface CreatePermissionParams {
  /** 权限编码 */
  permissionCode: string;
  /** 权限名称 */
  permissionName: string;
  /** 权限类型：1-菜单 2-按钮 3-API */
  permissionType: PermissionType;
  /** 父权限ID */
  parentId?: string;
  /** 关联菜单ID */
  menuId?: string;
  /** API路径 */
  apiPath?: string;
  /** 排序号 */
  sortOrder?: number;
  /** 状态：1-启用 0-禁用 */
  status?: StatusType;
  /** 备注 */
  remark?: string;
}

/**
 * 更新权限参数
 */
export interface UpdatePermissionParams extends Partial<CreatePermissionParams> {
  /** 权限ID */
  id: string;
  /** 版本号 */
  version: number;
}
