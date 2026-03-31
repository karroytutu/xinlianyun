/**
 * 权限检查 Hook
 * 从 Redux store 读取当前用户权限列表，提供权限检查方法
 */
import { useMemo } from 'react';
import { useSelector } from 'react-redux';
import type { RootState } from '@/store';

// Hook 返回值接口
export interface UsePermissionReturn {
  hasPermission: (permission: string) => boolean;
  hasAnyPermission: (permissions: string[]) => boolean;
  hasAllPermissions: (permissions: string[]) => boolean;
  permissions: string[];
  isAdmin: boolean; // 是否是超级管理员（拥有所有权限）
}

export function usePermission(): UsePermissionReturn {
  // 从 Redux store 获取用户权限列表
  const permissions = useSelector((state: RootState) => state.auth.userInfo?.permissions || []);

  // 检查是否有某个权限
  const hasPermission = useMemo(() => {
    return (permission: string): boolean => {
      if (!permission) return true; // 空权限默认允许
      if (!permissions || permissions.length === 0) return false;
      // 超级管理员拥有所有权限
      if (permissions.includes('*')) return true;
      return permissions.includes(permission);
    };
  }, [permissions]);

  // 检查是否有任意一个权限
  const hasAnyPermission = useMemo(() => {
    return (permissionList: string[]): boolean => {
      if (!permissionList || permissionList.length === 0) return true;
      if (!permissions || permissions.length === 0) return false;
      // 超级管理员拥有所有权限
      if (permissions.includes('*')) return true;
      return permissionList.some((p) => permissions.includes(p));
    };
  }, [permissions]);

  // 检查是否拥有所有权限
  const hasAllPermissions = useMemo(() => {
    return (permissionList: string[]): boolean => {
      if (!permissionList || permissionList.length === 0) return true;
      if (!permissions || permissions.length === 0) return false;
      // 超级管理员拥有所有权限
      if (permissions.includes('*')) return true;
      return permissionList.every((p) => permissions.includes(p));
    };
  }, [permissions]);

  // 是否是超级管理员
  const isAdmin = useMemo(() => {
    return permissions.includes('*') || permissions.includes('admin');
  }, [permissions]);

  return {
    hasPermission,
    hasAnyPermission,
    hasAllPermissions,
    permissions,
    isAdmin,
  };
}

export default usePermission;
