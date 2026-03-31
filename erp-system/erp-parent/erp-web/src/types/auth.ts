/**
 * 认证相关类型定义
 */

// 菜单树节点
export interface MenuTreeNode {
  id: string;
  menuName: string;
  menuCode: string;
  menuType: 'DIRECTORY' | 'MENU' | 'BUTTON';
  path?: string;
  icon?: string;
  sortOrder: number;
  children?: MenuTreeNode[];
}

// 用户信息
export interface UserInfo {
  id: string;
  username: string;
  realName?: string;
  avatar?: string;
  email?: string;
  phone?: string;
  roles: string[];
  permissions: string[];
}

// 登录请求参数
export interface LoginParams {
  username: string;
  password: string;
  remember?: boolean;
}

// 登录响应数据
export interface LoginResult {
  token: string;
  userInfo: UserInfo;
}

// 认证状态
export interface AuthState {
  token: string | null;
  userInfo: UserInfo | null;
  isAuthenticated: boolean;
  loading: boolean;
  menus: MenuTreeNode[];
}
