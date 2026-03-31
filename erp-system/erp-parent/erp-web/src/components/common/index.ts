/**
 * 通用组件导出索引
 * 统一导出所有通用组件
 */

// 搜索表单组件
export { default as SearchForm } from './SearchForm';
export type { SearchFormProps, SearchField } from './SearchForm';

// 数据表格组件
export { default as DataTable } from './DataTable';
export type { DataTableProps, PaginationConfig } from './DataTable';

// 表单弹窗组件
export { default as FormModal } from './FormModal';
export type { FormModalProps } from './FormModal';

// 详情抽屉组件
export { default as DetailDrawer } from './DetailDrawer';
export type { DetailDrawerProps, DetailItem } from './DetailDrawer';

// 状态标签组件
export { default as StatusTag } from './StatusTag';
export type { StatusTagProps, StatusMapItem } from './StatusTag';
export { defaultStatusMaps } from './StatusTag';

// 权限按钮组件
export { default as PermissionButton } from './PermissionButton';
export type { PermissionButtonProps } from './PermissionButton';

// 树形选择器组件
export { default as TreeSelector } from './TreeSelector';
export type { TreeSelectorProps } from './TreeSelector';
