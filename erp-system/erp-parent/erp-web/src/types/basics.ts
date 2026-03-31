/**
 * 基础资料类型定义
 * 包含组织、商品、SKU、供应商、仓库、车辆等类型
 */

import type { PageParams } from './api';
import type { BaseEntity, StatusType, TreeNode, Address, BankAccount, ContactInfo } from './common';

/**
 * 组织架构实体
 */
export interface Organization extends BaseEntity, Address {
  /** 组织编码 */
  orgCode: string;
  /** 组织名称 */
  orgName: string;
  /** 组织类型：1-公司 2-部门 3-小组 */
  orgType: number;
  /** 父组织ID */
  parentId?: string;
  /** 父级路径 */
  parentPath?: string;
  /** 层级深度 */
  level: number;
  /** 负责人ID */
  leaderId?: string;
  /** 负责人姓名 */
  leaderName?: string;
  /** 联系电话 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 排序号 */
  sortOrder: number;
  /** 状态：1-启用 0-禁用 */
  status: StatusType;
  /** 备注 */
  remark?: string;
  /** 子组织列表（树形结构用） */
  children?: Organization[];
}

/**
 * 组织树节点
 */
export interface OrganizationTreeNode extends TreeNode {
  /** 组织类型 */
  orgType: number;
  /** 负责人ID */
  leaderId?: string;
  /** 负责人姓名 */
  leaderName?: string;
  /** 联系电话 */
  phone?: string;
  /** 邮箱 */
  email?: string;
}

/**
 * 组织查询参数
 */
export interface OrganizationQuery extends PageParams {
  /** 组织编码 */
  orgCode?: string;
  /** 组织名称 */
  orgName?: string;
  /** 组织类型 */
  orgType?: number;
  /** 父组织ID */
  parentId?: string;
  /** 状态 */
  status?: StatusType;
}

/**
 * 创建组织参数
 */
export interface CreateOrganizationParams {
  /** 组织编码 */
  orgCode: string;
  /** 组织名称 */
  orgName: string;
  /** 父组织ID */
  parentId?: string;
  /** 组织类型 */
  orgType: number;
  /** 负责人ID */
  leaderId?: string;
  /** 负责人姓名 */
  leaderName?: string;
  /** 联系电话 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 排序号 */
  sortOrder?: number;
  /** 备注 */
  remark?: string;
}

/**
 * 更新组织参数
 */
export interface UpdateOrganizationParams {
  /** 组织名称 */
  orgName?: string;
  /** 父组织ID */
  parentId?: string;
  /** 组织类型 */
  orgType?: number;
  /** 负责人ID */
  leaderId?: string;
  /** 负责人姓名 */
  leaderName?: string;
  /** 联系电话 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 排序号 */
  sortOrder?: number;
  /** 状态 */
  status?: StatusType;
  /** 备注 */
  remark?: string;
  /** 版本号 */
  version: number;
}

/**
 * 商品分类实体
 */
export interface ProductCategory extends BaseEntity {
  /** 分类编码 */
  categoryCode: string;
  /** 分类名称 */
  categoryName: string;
  /** 父分类ID */
  parentId?: string;
  /** 父级路径 */
  parentPath?: string;
  /** 层级深度（1-3） */
  level: number;
  /** 排序号 */
  sortOrder: number;
  /** 状态：1-启用 0-禁用 */
  status: StatusType;
  /** 备注 */
  remark?: string;
  /** 子分类列表（树形结构用） */
  children?: ProductCategory[];
}

/**
 * 商品分类树节点
 */
export interface ProductCategoryTreeNode extends TreeNode {
  /** 层级深度 */
  level: number;
}

/**
 * 商品分类查询参数
 */
export interface ProductCategoryQuery {
  /** 分类编码 */
  categoryCode?: string;
  /** 分类名称 */
  categoryName?: string;
  /** 父分类ID */
  parentId?: string;
  /** 状态 */
  status?: StatusType;
}

/**
 * 商品实体
 */
export interface Product extends BaseEntity {
  /** 商品编码 */
  productCode: string;
  /** 商品名称 */
  productName: string;
  /** 分类ID */
  categoryId?: string;
  /** 分类名称 */
  categoryName?: string;
  /** 品牌 */
  brand?: string;
  /** 产地 */
  origin?: string;
  /** 基本单位 */
  baseUnit: string;
  /** 默认销售价格 */
  defaultPrice: number;
  /** 成本价 */
  costPrice?: number;
  /** 商品图片URL */
  imageUrl?: string;
  /** 商品描述 */
  description?: string;
  /** 状态：1-上架 0-下架 */
  status: StatusType;
  /** 备注 */
  remark?: string;
}

/**
 * 商品查询参数
 */
export interface ProductQuery extends PageParams {
  /** 商品编码 */
  productCode?: string;
  /** 商品名称 */
  productName?: string;
  /** 分类ID */
  categoryId?: string;
  /** 品牌 */
  brand?: string;
  /** 状态 */
  status?: StatusType;
}

/**
 * 创建商品参数
 */
export interface CreateProductParams {
  /** 商品编码 */
  productCode: string;
  /** 商品名称 */
  productName: string;
  /** 分类ID */
  categoryId?: string;
  /** 品牌 */
  brand?: string;
  /** 产地 */
  origin?: string;
  /** 基本单位 */
  baseUnit: string;
  /** 默认销售价格 */
  defaultPrice: number;
  /** 成本价 */
  costPrice?: number;
  /** 商品图片URL */
  imageUrl?: string;
  /** 商品描述 */
  description?: string;
  /** SKU列表 */
  skuList?: CreateSkuParams[];
  /** 备注 */
  remark?: string;
}

/**
 * 更新商品参数
 */
export interface UpdateProductParams {
  /** 商品ID */
  id: string;
  /** 商品名称 */
  productName?: string;
  /** 分类ID */
  categoryId?: string;
  /** 品牌 */
  brand?: string;
  /** 产地 */
  origin?: string;
  /** 基本单位 */
  baseUnit?: string;
  /** 默认销售价格 */
  defaultPrice?: number;
  /** 成本价 */
  costPrice?: number;
  /** 商品图片URL */
  imageUrl?: string;
  /** 商品描述 */
  description?: string;
  /** 状态 */
  status?: StatusType;
  /** 备注 */
  remark?: string;
  /** 版本号 */
  version: number;
}

/**
 * 商品SKU实体
 */
export interface ProductSku extends BaseEntity {
  /** SKU编码 */
  skuCode: string;
  /** SKU名称 */
  skuName: string;
  /** 商品ID */
  productId: string;
  /** 商品编码 */
  productCode?: string;
  /** 商品名称 */
  productName?: string;
  /** 规格描述 */
  spec?: string;
  /** 条形码 */
  barcode?: string;
  /** 单位 */
  unit: string;
  /** 销售价格 */
  salePrice: number;
  /** 成本价 */
  costPrice?: number;
  /** 是否默认SKU：1-是 0-否 */
  isDefault: number;
  /** 状态：1-启用 0-禁用 */
  status: StatusType;
  /** 备注 */
  remark?: string;
}

/**
 * SKU查询参数
 */
/** SKU 类型别名 */
export type Sku = ProductSku;

/** 创建商品分类参数 */
export interface CreateCategoryParams {
  /** 分类编码 */
  categoryCode: string;
  /** 分类名称 */
  categoryName: string;
  /** 父分类ID */
  parentId?: string;
  /** 层级深度 */
  level?: number;
  /** 排序号 */
  sortOrder?: number;
  /** 备注 */
  remark?: string;
}

/** 更新商品分类参数 */
export interface UpdateCategoryParams {
  /** 分类ID */
  id: string;
  /** 分类名称 */
  categoryName?: string;
  /** 父分类ID */
  parentId?: string;
  /** 排序号 */
  sortOrder?: number;
  /** 状态 */
  status?: StatusType;
  /** 备注 */
  remark?: string;
  /** 版本号 */
  version: number;
}

export interface SkuQuery extends PageParams {
  /** SKU编码 */
  skuCode?: string;
  /** SKU名称 */
  skuName?: string;
  /** 商品ID */
  productId?: string;
  /** 商品编码 */
  productCode?: string;
  /** 条形码 */
  barcode?: string;
  /** 状态 */
  status?: StatusType;
}

/**
 * 创建SKU参数
 */
export interface CreateSkuParams {
  /** SKU编码 */
  skuCode: string;
  /** SKU名称 */
  skuName: string;
  /** 商品ID */
  productId: string;
  /** 规格描述 */
  spec?: string;
  /** 条形码 */
  barcode?: string;
  /** 单位 */
  unit: string;
  /** 销售价格 */
  salePrice: number;
  /** 成本价 */
  costPrice?: number;
  /** 是否默认SKU */
  isDefault?: number;
  /** 备注 */
  remark?: string;
}

/**
 * 更新SKU参数
 */
export interface UpdateSkuParams {
  /** SKU ID */
  id: string;
  /** SKU名称 */
  skuName?: string;
  /** 规格描述 */
  spec?: string;
  /** 条形码 */
  barcode?: string;
  /** 单位 */
  unit?: string;
  /** 销售价格 */
  salePrice?: number;
  /** 成本价 */
  costPrice?: number;
  /** 是否默认SKU */
  isDefault?: number;
  /** 状态 */
  status?: StatusType;
  /** 备注 */
  remark?: string;
  /** 版本号 */
  version: number;
}

/**
 * 供应商实体
 */
export interface Supplier extends BaseEntity, ContactInfo, Address, BankAccount {
  /** 供应商编码 */
  supplierCode: string;
  /** 供应商名称 */
  supplierName: string;
  /** 供应商等级：1-战略 2-重点 3-普通 */
  supplierLevel: number;
  /** 账期（天） */
  paymentDays: number;
  /** 信用额度 */
  creditLimit?: number;
  /** 状态：1-合作中 0-已停用 */
  status: StatusType;
  /** 备注 */
  remark?: string;
}

/**
 * 供应商查询参数
 */
export interface SupplierQuery extends PageParams {
  /** 供应商编码 */
  supplierCode?: string;
  /** 供应商名称 */
  supplierName?: string;
  /** 供应商等级 */
  supplierLevel?: number;
  /** 联系人 */
  contact?: string;
  /** 状态 */
  status?: StatusType;
}

/**
 * 创建供应商参数
 */
export interface CreateSupplierParams {
  /** 供应商编码 */
  supplierCode: string;
  /** 供应商名称 */
  supplierName: string;
  /** 供应商等级 */
  supplierLevel?: number;
  /** 联系人 */
  contact?: string;
  /** 联系电话 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 地址 */
  address?: string;
  /** 开户银行 */
  bankName?: string;
  /** 银行账号 */
  bankAccount?: string;
  /** 税号 */
  taxNo?: string;
  /** 账期（天） */
  paymentDays?: number;
  /** 信用额度 */
  creditLimit?: number;
  /** 备注 */
  remark?: string;
}

/**
 * 更新供应商参数
 */
export interface UpdateSupplierParams {
  /** 供应商名称 */
  supplierName?: string;
  /** 供应商等级 */
  supplierLevel?: number;
  /** 联系人 */
  contact?: string;
  /** 联系电话 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 地址 */
  address?: string;
  /** 开户银行 */
  bankName?: string;
  /** 银行账号 */
  bankAccount?: string;
  /** 税号 */
  taxNo?: string;
  /** 账期（天） */
  paymentDays?: number;
  /** 信用额度 */
  creditLimit?: number;
  /** 状态 */
  status?: StatusType;
  /** 备注 */
  remark?: string;
  /** 版本号 */
  version: number;
}

/**
 * 仓库实体
 */
export interface Warehouse extends BaseEntity, Address {
  /** 仓库编码 */
  warehouseCode: string;
  /** 仓库名称 */
  warehouseName: string;
  /** 仓库类型：1-常温仓 2-冷藏仓 3-冷冻仓 */
  warehouseType: number;
  /** 管理员ID */
  managerId?: string;
  /** 管理员姓名 */
  managerName?: string;
  /** 管理员电话 */
  managerPhone?: string;
  /** 库容量（SKU数） */
  capacity?: number;
  /** 面积（平方米） */
  area?: number;
  /** 状态：1-启用 0-禁用 */
  status: StatusType;
  /** 备注 */
  remark?: string;
}

/**
 * 仓库查询参数
 */
export interface WarehouseQuery extends PageParams {
  /** 仓库编码 */
  warehouseCode?: string;
  /** 仓库名称 */
  warehouseName?: string;
  /** 仓库类型 */
  warehouseType?: number;
  /** 管理员姓名 */
  managerName?: string;
  /** 状态 */
  status?: StatusType;
}

/**
 * 创建仓库参数
 */
export interface CreateWarehouseParams {
  /** 仓库编码 */
  warehouseCode: string;
  /** 仓库名称 */
  warehouseName: string;
  /** 仓库类型 */
  warehouseType?: number;
  /** 地址 */
  address?: string;
  /** 管理员姓名 */
  managerName?: string;
  /** 管理员电话 */
  managerPhone?: string;
  /** 库容量（SKU数） */
  capacity?: number;
  /** 面积（平方米） */
  area?: number;
  /** 备注 */
  remark?: string;
}

/**
 * 更新仓库参数
 */
export interface UpdateWarehouseParams {
  /** 仓库名称 */
  warehouseName?: string;
  /** 仓库类型 */
  warehouseType?: number;
  /** 地址 */
  address?: string;
  /** 管理员姓名 */
  managerName?: string;
  /** 管理员电话 */
  managerPhone?: string;
  /** 库容量（SKU数） */
  capacity?: number;
  /** 面积（平方米） */
  area?: number;
  /** 状态 */
  status?: StatusType;
  /** 备注 */
  remark?: string;
  /** 版本号 */
  version: number;
}

/**
 * 仓库库区实体
 */
export interface WarehouseArea extends BaseEntity {
  /** 仓库ID */
  warehouseId: string;
  /** 库区编码 */
  areaCode: string;
  /** 库区名称 */
  areaName: string;
  /** 库区类型 */
  areaType?: string;
  /** 排序号 */
  sortOrder: number;
  /** 状态 */
  status: StatusType;
  /** 备注 */
  remark?: string;
}

/**
 * 库位实体
 */
export interface WarehouseLocation extends BaseEntity {
  /** 仓库ID */
  warehouseId: string;
  /** 库区ID */
  areaId?: string;
  /** 库位编码 */
  locationCode: string;
  /** 库位名称 */
  locationName: string;
  /** 库位类型 */
  locationType?: string;
  /** 排序号 */
  sortOrder: number;
  /** 状态 */
  status: StatusType;
  /** 备注 */
  remark?: string;
}

/**
 * 车辆实体
 */
export interface Vehicle extends BaseEntity {
  /** 车辆编码 */
  vehicleCode: string;
  /** 车牌号 */
  plateNumber: string;
  /** 车辆类型：1-厢式货车 2-面包车 3-冷链车 */
  vehicleType: number;
  /** 司机姓名 */
  driverName?: string;
  /** 司机电话 */
  driverPhone?: string;
  /** 载重（吨） */
  loadCapacity?: number;
  /** 容积（立方米） */
  volumeCapacity?: number;
  /** 所属仓库ID */
  warehouseId?: string;
  /** 所属仓库名称 */
  warehouseName?: string;
  /** 状态：1-可用 0-停用 */
  status: StatusType;
  /** 备注 */
  remark?: string;
}

/**
 * 车辆查询参数
 */
export interface VehicleQuery extends PageParams {
  /** 车辆编码 */
  vehicleCode?: string;
  /** 车牌号 */
  plateNumber?: string;
  /** 车辆类型 */
  vehicleType?: number;
  /** 司机姓名 */
  driverName?: string;
  /** 所属仓库ID */
  warehouseId?: string;
  /** 状态 */
  status?: StatusType;
}

/**
 * 组织类型枚举
 */
export enum OrgTypeEnum {
  /** 公司 */
  COMPANY = 1,
  /** 部门 */
  DEPARTMENT = 2,
  /** 小组 */
  GROUP = 3,
}

/**
 * 仓库类型枚举
 */
export enum WarehouseTypeEnum {
  /** 常温仓 */
  NORMAL = 1,
  /** 冷藏仓 */
  COLD_STORAGE = 2,
  /** 冷冻仓 */
  FREEZER = 3,
}

/**
 * 供应商等级枚举
 */
export enum SupplierLevelEnum {
  /** 战略供应商 */
  STRATEGIC = 1,
  /** 重点供应商 */
  KEY = 2,
  /** 普通供应商 */
  NORMAL = 3,
}

/**
 * 车辆类型枚举
 */
export enum VehicleTypeEnum {
  /** 厢式货车 */
  TRUCK = 1,
  /** 面包车 */
  VAN = 2,
  /** 冷链车 */
  REFRIGERATED = 3,
}
