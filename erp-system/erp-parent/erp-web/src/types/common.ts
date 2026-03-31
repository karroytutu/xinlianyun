/**
 * 通用公共类型定义
 * 适用于快消品供应链ERP系统前端
 */

import type { PageParams } from './api';

/**
 * 树形节点接口
 * 用于组织架构、菜单、分类等树形结构
 */
export interface TreeNode {
  /** 节点ID */
  id: string;
  /** 节点编码 */
  code?: string;
  /** 节点名称 */
  name: string;
  /** 父节点ID */
  parentId?: string | null;
  /** 层级深度 */
  level?: number;
  /** 排序号 */
  sortOrder?: number;
  /** 状态 */
  status?: StatusType;
  /** 子节点列表 */
  children?: TreeNode[];
}

/**
 * 下拉选项接口
 * 用于表单下拉框、选择器等组件
 */
export interface SelectOption {
  /** 选项值 */
  value: string | number;
  /** 选项标签 */
  label: string;
  /** 是否禁用 */
  disabled?: boolean;
  /** 子选项（用于级联选择） */
  children?: SelectOption[];
}

/**
 * 通用状态枚举
 */
export enum StatusType {
  /** 启用/正常 */
  ENABLED = 1,
  /** 禁用/停用 */
  DISABLED = 0,
}

/**
 * 基础实体接口
 * 所有业务实体的公共字段
 */
export interface BaseEntity {
  /** 主键ID（Snowflake ID） */
  id: string;
  /** 创建时间 */
  createdAt: string;
  /** 创建人ID */
  createdBy?: string | null;
  /** 更新时间 */
  updatedAt: string;
  /** 更新人ID */
  updatedBy?: string | null;
  /** 删除标记：0-未删除 1-已删除 */
  isDeleted: number;
  /** 乐观锁版本号 */
  version: number;
}

/**
 * 排序参数接口
 */
export interface SortParams {
  /** 排序字段 */
  sortField?: string;
  /** 排序方式：asc-升序 desc-降序 */
  sortOrder?: 'asc' | 'desc';
}

/**
 * 通用查询参数接口
 * 包含分页和排序
 */
export interface CommonQuery extends PageParams, SortParams {
  /** 关键词搜索 */
  keyword?: string;
  /** 状态过滤 */
  status?: number;
  /** 开始时间 */
  startTime?: string;
  /** 结束时间 */
  endTime?: string;
}

/**
 * ID参数接口
 * 用于单个实体查询/删除
 */
export interface IdParam {
  /** 实体ID */
  id: string;
}

/**
 * 批量ID参数接口
 */
export interface IdsParam {
  /** 实体ID列表 */
  ids: string[];
}

/**
 * 操作结果接口
 */
export interface OperationResult {
  /** 是否成功 */
  success: boolean;
  /** 结果消息 */
  message?: string;
  /** 影响行数 */
  affected?: number;
}

/**
 * 键值对接口
 */
export interface KeyValue {
  /** 键 */
  key: string;
  /** 值 */
  value: string | number | boolean;
}

/**
 * 省市区地址接口
 */
export interface Address {
  /** 省份 */
  province?: string;
  /** 城市 */
  city?: string;
  /** 区/县 */
  district?: string;
  /** 详细地址 */
  address?: string;
}

/**
 * 银行账户信息接口
 */
export interface BankAccount {
  /** 开户银行 */
  bankName?: string;
  /** 银行账号 */
  bankAccount?: string;
  /** 税号 */
  taxNo?: string;
}

/**
 * 联系人基本信息接口
 */
export interface ContactInfo {
  /** 联系人 */
  contact?: string;
  /** 联系电话 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 传真 */
  fax?: string;
}

/**
 * 审计信息接口
 */
export interface AuditInfo {
  /** 审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝 */
  approvalStatus?: number;
  /** 审批人ID */
  approvalBy?: string | null;
  /** 审批时间 */
  approvalTime?: string | null;
  /** 审批备注 */
  approvalRemark?: string;
}

/**
 * 时间范围查询接口
 */
export interface TimeRangeQuery {
  /** 开始时间 */
  startTime?: string;
  /** 结束时间 */
  endTime?: string;
}

/**
 * 日期范围查询接口
 */
export interface DateRangeQuery {
  /** 开始日期 */
  startDate?: string;
  /** 结束日期 */
  endDate?: string;
}

/**
 * 数据权限枚举
 */
export enum DataScope {
  /** 全部数据 */
  ALL = 1,
  /** 本组织数据 */
  ORGANIZATION = 2,
  /** 本人数据 */
  SELF = 3,
}

/**
 * 组织类型枚举
 */
export enum OrgType {
  /** 公司 */
  COMPANY = 1,
  /** 部门 */
  DEPARTMENT = 2,
  /** 小组 */
  GROUP = 3,
}

/**
 * 菜单类型枚举
 */
export enum MenuType {
  /** 目录 */
  DIRECTORY = 1,
  /** 菜单 */
  MENU = 2,
  /** 按钮 */
  BUTTON = 3,
}

/**
 * 权限类型枚举
 */
export enum PermissionType {
  /** 菜单权限 */
  MENU = 1,
  /** 按钮权限 */
  BUTTON = 2,
  /** API权限 */
  API = 3,
}

