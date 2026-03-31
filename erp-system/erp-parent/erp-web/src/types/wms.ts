/**
 * 仓储物流管理（WMS）类型定义
 * 包含入库、出库、库存、配送等类型
 */

import type { PageParams } from '@/types/api';

// ==================== 枚举定义 ====================

/**
 * 入库类型枚举
 */
export enum InboundTypeEnum {
  /** 采购入库 */
  PURCHASE = 1,
  /** 退货入库 */
  RETURN = 2,
  /** 调拨入库 */
  TRANSFER = 3,
}

/**
 * 入库状态枚举
 */
export enum InboundStatusEnum {
  /** 草稿 */
  DRAFT = 1,
  /** 待收货 */
  PENDING = 2,
  /** 收货中 */
  RECEIVING = 3,
  /** 已完成 */
  COMPLETED = 4,
  /** 已取消 */
  CANCELLED = 5,
}

/**
 * 出库类型枚举
 */
export enum OutboundTypeEnum {
  /** 销售出库 */
  SALES = 1,
  /** 调拨出库 */
  TRANSFER = 2,
  /** 报损出库 */
  DAMAGE = 3,
}

/**
 * 出库状态枚举
 */
export enum OutboundStatusEnum {
  /** 草稿 */
  DRAFT = 1,
  /** 待拣货 */
  PENDING_PICK = 2,
  /** 拣货中 */
  PICKING = 3,
  /** 待核对 */
  PENDING_VERIFY = 4,
  /** 已发货 */
  SHIPPED = 5,
  /** 配送中 */
  DELIVERING = 6,
  /** 已送达 */
  DELIVERED = 7,
  /** 已取消 */
  CANCELLED = 8,
}

/**
 * 配送状态枚举
 */
export enum DeliveryStatusEnum {
  /** 待发货 */
  PENDING = 1,
  /** 配送中 */
  DELIVERING = 2,
  /** 已送达 */
  DELIVERED = 3,
  /** 签收异常 */
  EXCEPTION = 4,
}

/**
 * 库存变动类型枚举
 */
export enum InventoryChangeTypeEnum {
  /** 入库 */
  INBOUND = 1,
  /** 出库 */
  OUTBOUND = 2,
  /** 预留 */
  RESERVE = 3,
  /** 释放 */
  RELEASE = 4,
  /** 冻结 */
  FREEZE = 5,
  /** 解冻 */
  UNFREEZE = 6,
  /** 调整 */
  ADJUST = 7,
  /** 盘点 */
  CHECK = 8,
}

/**
 * 盘点类型枚举
 */
export enum StockCheckTypeEnum {
  /** 全盘 */
  FULL = 1,
  /** 抽盘 */
  SAMPLE = 2,
  /** 循环盘 */
  CYCLE = 3,
}

// ==================== 入库管理 ====================

/**
 * 入库单明细行
 */
export interface InboundItem {
  /** 明细ID */
  id: string;
  /** 入库单ID */
  inboundId: string;
  /** 入库单号 */
  inboundNo?: string;
  /** SKU ID */
  skuId: string;
  /** SKU编码 */
  skuCode?: string;
  /** SKU名称 */
  skuName?: string;
  /** 单位 */
  unit?: string;
  /** 批次号 */
  batchNo?: string;
  /** 生产日期 */
  productionDate?: string;
  /** 有效期至 */
  expiryDate?: string;
  /** 预期数量 */
  expectQty: number;
  /** 实收数量 */
  receivedQty?: number;
  /** 单价 */
  unitPrice?: number;
  /** 金额 */
  amount?: number;
  /** 库位编码 */
  locationCode?: string;
  /** 备注 */
  remark?: string;
}

/**
 * 入库单实体
 */
export interface InboundOrder {
  /** 入库单ID */
  id: string;
  /** 入库单号 */
  inboundNo: string;
  /** 仓库ID */
  warehouseId: string;
  /** 仓库名称 */
  warehouseName?: string;
  /** 入库类型：1-采购入库 2-退货入库 3-调拨入库 */
  inboundType: InboundTypeEnum;
  /** 入库类型名称 */
  inboundTypeName?: string;
  /** 来源单据ID */
  sourceId?: string;
  /** 来源单据编号 */
  sourceNo?: string;
  /** 供应商ID */
  supplierId?: string;
  /** 供应商名称 */
  supplierName?: string;
  /** 状态：1-草稿 2-待收货 3-收货中 4-已完成 5-已取消 */
  status: InboundStatusEnum;
  /** 状态名称 */
  statusName?: string;
  /** 商品总数量 */
  totalQty?: number;
  /** 总金额 */
  totalAmount?: number;
  /** 已收货数量 */
  receivedQty?: number;
  /** 收货完成时间 */
  receivedAt?: string;
  /** 完成时间 */
  completedAt?: string;
  /** 备注 */
  remark?: string;
  /** 明细列表（详情接口返回） */
  items?: InboundItem[];
  /** 创建时间 */
  createdAt?: string;
  /** 创建人名称 */
  createdByName?: string;
}

/**
 * 入库单查询参数
 */
export interface InboundOrderQuery extends PageParams {
  /** 仓库ID */
  warehouseId?: string;
  /** 入库类型 */
  inboundType?: InboundTypeEnum;
  /** 状态 */
  status?: InboundStatusEnum;
  /** 入库单号（模糊查询） */
  inboundNo?: string;
  /** 来源单据编号 */
  sourceNo?: string;
  /** 供应商ID */
  supplierId?: string;
  /** 开始日期 */
  startDate?: string;
  /** 结束日期 */
  endDate?: string;
}

/**
 * 创建入库单参数
 */
/** 创建入库单参数（API使用） */
export type CreateInboundOrderParams = CreateInboundParams;

export interface CreateInboundParams {
  /** 仓库ID */
  warehouseId: string;
  /** 入库类型 */
  inboundType: InboundTypeEnum;
  /** 来源单据ID */
  sourceId?: string;
  /** 来源单据编号 */
  sourceNo?: string;
  /** 供应商ID */
  supplierId?: string;
  /** 备注 */
  remark?: string;
  /** 入库明细 */
  items: Array<{
    skuId: string;
    batchNo?: string;
    productionDate?: string;
    expiryDate?: string;
    expectQty: number;
    unitPrice?: number;
    locationCode?: string;
  }>;
}

// ==================== 出库管理 ====================

/**
 * 出库单明细行
 */
export interface OutboundItem {
  /** 明细ID */
  id: string;
  /** 出库单ID */
  outboundId: string;
  /** 出库单号 */
  outboundNo?: string;
  /** SKU ID */
  skuId: string;
  /** SKU编码 */
  skuCode?: string;
  /** SKU名称 */
  skuName?: string;
  /** 单位 */
  unit?: string;
  /** 批次号 */
  batchNo?: string;
  /** 需求数量 */
  quantity: number;
  /** 已拣货数量 */
  pickedQty?: number;
  /** 已发货数量 */
  shippedQty?: number;
  /** 库位编码 */
  locationCode?: string;
  /** 备注 */
  remark?: string;
}

/**
 * 出库单实体
 */
export interface OutboundOrder {
  /** 出库单ID */
  id: string;
  /** 出库单号 */
  outboundNo: string;
  /** 仓库ID */
  warehouseId: string;
  /** 仓库名称 */
  warehouseName?: string;
  /** 出库类型：1-销售出库 2-调拨出库 3-报损出库 */
  outboundType: OutboundTypeEnum;
  /** 出库类型名称 */
  outboundTypeName?: string;
  /** 关联订单ID */
  orderId?: string;
  /** 关联订单编号 */
  orderNo?: string;
  /** 客户ID */
  customerId?: string;
  /** 客户名称 */
  customerName?: string;
  /** 状态：1-草稿 2-待拣货 3-拣货中 4-待核对 5-已发货 6-配送中 7-已送达 8-已取消 */
  status: OutboundStatusEnum;
  /** 状态名称 */
  statusName?: string;
  /** 商品总数量 */
  totalQty?: number;
  /** 已拣货数量 */
  pickedQty?: number;
  /** 已发货数量 */
  shippedQty?: number;
  /** 库存预留ID */
  reserveId?: string;
  /** 拣货完成时间 */
  pickedAt?: string;
  /** 发货时间 */
  shippedAt?: string;
  /** 备注 */
  remark?: string;
  /** 明细列表（详情接口返回） */
  items?: OutboundItem[];
  /** 创建时间 */
  createdAt?: string;
}

/**
 * 出库单查询参数
 */
export interface OutboundOrderQuery extends PageParams {
  /** 仓库ID */
  warehouseId?: string;
  /** 出库类型 */
  outboundType?: OutboundTypeEnum;
  /** 状态 */
  status?: OutboundStatusEnum;
  /** 出库单号（模糊查询） */
  outboundNo?: string;
  /** 订单编号 */
  orderNo?: string;
  /** 客户ID */
  customerId?: string;
  /** 开始日期 */
  startDate?: string;
  /** 结束日期 */
  endDate?: string;
}

/**
 * 创建出库单参数（API使用）
 */
export type CreateOutboundOrderParams = CreateOutboundParams;

/**
 * 创建出库单参数
 */
export interface CreateOutboundParams {
  /** 仓库ID */
  warehouseId: string;
  /** 出库类型 */
  outboundType: OutboundTypeEnum;
  /** 关联订单ID（销售出库时必填） */
  orderId?: string;
  /** 关联订单编号 */
  orderNo?: string;
  /** 客户ID（销售出库时必填） */
  customerId?: string;
  /** 库存预留ID */
  reserveId?: string;
  /** 备注 */
  remark?: string;
  /** 出库明细 */
  items: Array<{
    skuId: string;
    quantity: number;
    batchNo?: string;
  }>;
}

// ==================== 库存管理 ====================

/**
 * 库存实体
 */
export interface Inventory {
  /** 库存ID */
  id: string;
  /** 仓库ID */
  warehouseId: string;
  /** 仓库名称 */
  warehouseName?: string;
  /** SKU ID */
  skuId: string;
  /** SKU编码 */
  skuCode?: string;
  /** SKU名称 */
  skuName?: string;
  /** 批次号 */
  batchNo?: string;
  /** 实际库存数量 */
  actualQty: number;
  /** 已预留数量 */
  reservedQty: number;
  /** 冻结数量 */
  frozenQty: number;
  /** 可用库存数量 */
  availableQty: number;
  /** 在途数量 */
  inTransitQty?: number;
  /** 最低库存预警 */
  minStock?: number;
  /** 最高库存上限 */
  maxStock?: number;
  /** 成本价 */
  costPrice?: number;
  /** 生产日期 */
  productionDate?: string;
  /** 有效期至 */
  expiryDate?: string;
  /** 库位编码 */
  locationCode?: string;
  /** 最后入库时间 */
  lastInboundAt?: string;
  /** 最后出库时间 */
  lastOutboundAt?: string;
  /** 是否低库存 */
  isLowStock?: boolean;
}

/**
 * 库存查询参数
 */
export interface InventoryQuery extends PageParams {
  /** 仓库ID */
  warehouseId?: string;
  /** SKU ID */
  skuId?: string;
  /** SKU编码（模糊查询） */
  skuCode?: string;
  /** SKU名称（模糊查询） */
  skuName?: string;
  /** 批次号 */
  batchNo?: string;
  /** 是否有库存 */
  hasStock?: boolean;
  /** 是否低库存预警 */
  lowStock?: boolean;
}

/**
 * 库存变动记录实体
 */
export interface InventoryRecord {
  /** 记录ID */
  id: string;
  /** 仓库ID */
  warehouseId: string;
  /** 仓库名称 */
  warehouseName?: string;
  /** SKU ID */
  skuId: string;
  /** SKU编码 */
  skuCode?: string;
  /** SKU名称 */
  skuName?: string;
  /** 批次号 */
  batchNo?: string;
  /** 变动类型：1-入库 2-出库 3-预留 4-释放 5-冻结 6-解冻 7-调整 8-盘点 */
  changeType: InventoryChangeTypeEnum;
  /** 变动类型名称 */
  changeTypeName?: string;
  /** 变动数量（正数增加，负数减少） */
  changeQty: number;
  /** 变动前数量 */
  beforeQty: number;
  /** 变动后数量 */
  afterQty: number;
  /** 来源类型 */
  sourceType?: string;
  /** 来源单据ID */
  sourceId?: string;
  /** 来源单据编号 */
  sourceNo?: string;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
}

/**
 * 库存变动记录查询参数
 */
export interface InventoryRecordQuery extends PageParams {
  /** 仓库ID */
  warehouseId?: string;
  /** SKU ID */
  skuId?: string;
  /** 变动类型 */
  changeType?: InventoryChangeTypeEnum;
  /** 开始日期 */
  startDate?: string;
  /** 结束日期 */
  endDate?: string;
}

// ==================== 配送管理 ====================

/**
 * 配送单实体
 */
export interface DeliveryOrder {
  /** 配送单ID */
  id: string;
  /** 配送单号 */
  deliveryNo: string;
  /** 关联订单ID */
  orderId?: string;
  /** 关联订单编号 */
  orderNo?: string;
  /** 出库单ID */
  outboundId?: string;
  /** 出库单号 */
  outboundNo?: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 仓库名称 */
  warehouseName?: string;
  /** 客户ID */
  customerId?: string;
  /** 客户名称 */
  customerName?: string;
  /** 客户电话 */
  customerPhone?: string;
  /** 配送地址 */
  destination?: string;
  /** 配送员ID */
  deliveryPersonId?: string;
  /** 配送员姓名 */
  deliveryPerson?: string;
  /** 配送员电话 */
  deliveryPhone?: string;
  /** 车辆ID */
  vehicleId?: string;
  /** 车牌号 */
  vehicleNo?: string;
  /** 状态：1-待发货 2-配送中 3-已送达 4-签收异常 */
  status: DeliveryStatusEnum;
  /** 状态名称 */
  statusName?: string;
  /** 配送总数量 */
  totalQty?: number;
  /** 发货时间 */
  shippedAt?: string;
  /** 送达时间 */
  deliveredAt?: string;
  /** 签收数量 */
  signedQty?: number;
  /** 签收人 */
  signedBy?: string;
  /** 签收时间 */
  signedAt?: string;
  /** 签收备注 */
  signRemark?: string;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
}

/**
 * 配送单查询参数
 */
export interface DeliveryOrderQuery extends PageParams {
  /** 仓库ID */
  warehouseId?: string;
  /** 状态 */
  status?: DeliveryStatusEnum;
  /** 配送单号（模糊查询） */
  deliveryNo?: string;
  /** 订单编号 */
  orderNo?: string;
  /** 客户ID */
  customerId?: string;
  /** 配送员ID */
  deliveryPersonId?: string;
  /** 开始日期 */
  startDate?: string;
  /** 结束日期 */
  endDate?: string;
}
