/**
 * 权限按钮组件
 * 包装 Ant Design Button，根据用户权限控制显示/禁用
 */
import React from 'react';
import { Button } from 'antd';
import type { ButtonProps } from 'antd/es/button';
import { usePermission } from '@/composables/usePermission';

// 组件 Props 定义
export interface PermissionButtonProps extends ButtonProps {
  permission: string; // 权限编码，如 'system:user:create'
  fallback?: 'hidden' | 'disabled'; // 无权限时的行为，默认 hidden
}

const PermissionButton: React.FC<PermissionButtonProps> = ({
  permission,
  fallback = 'hidden',
  disabled,
  ...buttonProps
}) => {
  const { hasPermission } = usePermission();
  const hasAuth = hasPermission(permission);

  // 无权限时隐藏按钮
  if (!hasAuth && fallback === 'hidden') {
    return null;
  }

  // 无权限时禁用按钮
  if (!hasAuth && fallback === 'disabled') {
    return (
      <Button
        {...buttonProps}
        disabled={true}
        title="无权限执行此操作"
      />
    );
  }

  return <Button {...buttonProps} disabled={disabled} />;
};

export default PermissionButton;
