/**
 * 业务 Hooks 导出索引
 * 统一导出所有可复用的业务 Hooks
 */

// 表格数据管理 Hook
export { useTable } from './useTable';
export type { UseTableOptions, UseTableReturn } from './useTable';

// 表单管理 Hook
export { useForm } from './useForm';
export type { UseFormOptions, UseFormReturn } from './useForm';

// 权限检查 Hook
export { usePermission } from './usePermission';
export type { UsePermissionReturn } from './usePermission';
