/**
 * 订单管理类型定义
 * 包含销售订单、采购订单、退货订单及相关枚举
 */

import type { PageParams } from '@/types/api';

// ==================== 枚举定义 ====================

/**
 * 销售订单状态枚举
 */
export enum OrderStatusEnum {
  /** 草稿 */
  DRAFT = 1,
  /** 已提交 */
  SUBMITTED = 2,
  /** 已确认 */
  CONFIRMED = 3,
  /** 仓库处理中 */
  WAREHOUSE_PROCESSING = 4,
  /** 已发货 */
  SHIPPED = 5,
  /** 已送达 */
  DELIVERED = 6,
  /** 已完成 */
  COMPLETED = 7,
  /** 已取消 */
  CANCELLED = 8,
}

/**
 * 支付状态枚举
 */
export enum PaymentStatusEnum {
  /** 未支付 */
  UNPAID = 1,
  /** 部分支付 */
  PARTIAL = 2,
  /** 已支付 */
  PAID = 3,
}

/**
 * 配送状态枚举
 */
export enum DeliveryStatusEnum {
  /** 待配送 */
  PENDING = 1,
  /** 配送中 */
  DELIVERING = 2,
  /** 已送达 */
  DELIVERED = 3,
}

/**
 * 订单来源枚举
 */
export enum OrderSourceEnum {
  /** PC端 */
  PC = 1,
  /** 移动端 */
  MOBILE = 2,
  /** 小程序 */
  MINI_PROGRAM = 3,
  /** API接入 */
  API = 4,
}

/**
 * 审批状态枚举
 */
export enum ApprovalStatusEnum {
  /** 无需审批 */
  NOT_REQUIRED = 1,
  /** 待审批 */
  PENDING = 2,
  /** 审批通过 */
  APPROVED = 3,
  /** 审批拒绝 */
  REJECTED = 4,
}

/**
 * 采购订单状态枚举
 */
export enum PurchaseOrderStatusEnum {
  /** 草稿 */
  DRAFT = 1,
  /** 已提交 */
  SUBMITTED = 2,
  /** 已确认 */
  CONFIRMED = 3,
  /** 部分入库 */
  PARTIAL_RECEIVED = 4,
  /** 已完成 */
  COMPLETED = 5,
  /** 已取消 */
  CANCELLED = 6,
}

/**
 * 退货类型枚举
 */
export enum ReturnTypeEnum {
  /** 退货 */
  RETURN = 1,
  /** 换货 */
  EXCHANGE = 2,
}

/**
 * 退货状态枚举
 */
export enum ReturnStatusEnum {
  /** 草稿 */
  DRAFT = 1,
  /** 已提交 */
  SUBMITTED = 2,
  /** 已确认 */
  CONFIRMED = 3,
  /** 已收货 */
  RECEIVED = 4,
  /** 已处理 */
  PROCESSED = 5,
  /** 已完成 */
  COMPLETED = 6,
  /** 已取消 */
  CANCELLED = 7,
}

/**
 * 退款状态枚举
 */
export enum RefundStatusEnum {
  /** 未退款 */
  NO_REFUND = 1,
  /** 已退款 */
  REFUNDED = 2,
}

// ==================== 销售订单 ====================

/**
 * 销售订单明细行
 */
export interface SalesOrderItem {
  /** 明细ID */
  id: string;
  /** 订单ID */
  orderId: string;
  /** SKU ID */
  skuId: string;
  /** SKU编码 */
  skuCode?: string;
  /** SKU名称 */
  skuName?: string;
  /** 商品ID */
  productId?: string;
  /** 商品名称 */
  productName?: string;
  /** 单位 */
  unit?: string;
  /** 订单数量 */
  quantity: number;
  /** 已发货数量 */
  shippedQty?: number;
  /** 已收货数量 */
  receivedQty?: number;
  /** 单价 */
  unitPrice: number;
  /** 原价 */
  originalPrice?: number;
  /** 折扣率 */
  discountRate?: number;
  /** 折扣金额 */
  discountAmount?: number;
  /** 行小计金额 */
  amount: number;
  /** 税率 */
  taxRate?: number;
  /** 税额 */
  taxAmount?: number;
  /** 促销ID */
  promotionId?: string;
  /** 促销优惠金额 */
  promotionAmount?: number;
  /** 备注 */
  remark?: string;
}

/**
 * 销售订单实体
 */
export interface SalesOrder {
  /** 订单ID */
  id: string;
  /** 订单编号 */
  orderNo: string;
  /** 客户ID */
  customerId: string;
  /** 客户名称 */
  customerName?: string;
  /** 销售员ID */
  salespersonId?: string;
  /** 销售员姓名 */
  salespersonName?: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 仓库名称 */
  warehouseName?: string;
  /** 订单状态：1-草稿 2-已提交 3-已确认 4-仓库处理中 5-已发货 6-已送达 7-已完成 8-已取消 */
  status: OrderStatusEnum;
  /** 支付状态：1-未支付 2-部分支付 3-已支付 */
  paymentStatus: PaymentStatusEnum;
  /** 配送状态：1-待配送 2-配送中 3-已送达 */
  deliveryStatus?: DeliveryStatusEnum;
  /** 审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝 */
  approvalStatus?: ApprovalStatusEnum;
  /** 订单来源：1-PC端 2-移动端 3-小程序 4-API */
  orderSource?: OrderSourceEnum;
  /** 商品总金额 */
  totalAmount: number;
  /** 订单总金额（含税后折扣） */
  orderAmount: number;
  /** 折扣金额 */
  discountAmount?: number;
  /** 优惠券折扣 */
  couponAmount?: number;
  /** 促销折扣 */
  promotionAmount?: number;
  /** 税额 */
  taxAmount?: number;
  /** 实付金额 */
  paidAmount?: number;
  /** 待付金额 */
  unpaidAmount?: number;
  /** 配送地址 */
  deliveryAddress?: string;
  /** 收货人 */
  receiverName?: string;
  /** 收货人电话 */
  receiverPhone?: string;
  /** 要求送达时间 */
  requestDeliveryTime?: string;
  /** 实际送达时间 */
  actualDeliveryTime?: string;
  /** 审批人ID */
  approvedBy?: string;
  /** 审批人姓名 */
  approvedByName?: string;
  /** 审批时间 */
  approvedAt?: string;
  /** 审批拒绝原因 */
  rejectReason?: string;
  /** 取消原因 */
  cancelReason?: string;
  /** 优惠券ID */
  couponId?: string;
  /** 优惠券号 */
  couponNo?: string;
  /** 备注 */
  remark?: string;
  /** 明细列表（详情接口返回） */
  items?: SalesOrderItem[];
  /** 创建时间 */
  createdAt?: string;
  /** 更新时间 */
  updatedAt?: string;
}

/**
 * 销售订单查询参数
 */
export interface SalesOrderQuery extends PageParams {
  /** 订单编号（模糊查询） */
  orderNo?: string;
  /** 客户ID */
  customerId?: string;
  /** 客户名称（模糊查询） */
  customerName?: string;
  /** 销售员ID */
  salespersonId?: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 订单状态 */
  status?: OrderStatusEnum;
  /** 支付状态 */
  paymentStatus?: PaymentStatusEnum;
  /** 配送状态 */
  deliveryStatus?: DeliveryStatusEnum;
  /** 审批状态 */
  approvalStatus?: ApprovalStatusEnum;
  /** 订单来源 */
  orderSource?: OrderSourceEnum;
  /** 创建时间开始 */
  createdAtStart?: string;
  /** 创建时间结束 */
  createdAtEnd?: string;
}

/**
 * 创建销售订单参数
 */
export interface CreateSalesOrderParams {
  /** 客户ID */
  customerId: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 配送地址 */
  deliveryAddress?: string;
  /** 收货人 */
  receiverName?: string;
  /** 收货人电话 */
  receiverPhone?: string;
  /** 要求送达时间 */
  requestDeliveryTime?: string;
  /** 优惠券ID */
  couponId?: string;
  /** 备注 */
  remark?: string;
  /** 订单明细 */
  items: Array<{
    skuId: string;
    quantity: number;
    unitPrice: number;
    remark?: string;
  }>;
}

/**
 * 更新销售订单参数
 */
export interface UpdateSalesOrderParams {
  /** 订单ID */
  id: string;
  /** 配送地址 */
  deliveryAddress?: string;
  /** 收货人 */
  receiverName?: string;
  /** 收货人电话 */
  receiverPhone?: string;
  /** 要求送达时间 */
  requestDeliveryTime?: string;
  /** 备注 */
  remark?: string;
  /** 版本号（乐观锁） */
  version: number;
}

/**
 * 驳回订单参数
 */
export interface RejectOrderParams {
  /** 驳回原因 */
  reason: string;
}

/**
 * 取消订单参数
 */
export interface CancelOrderParams {
  /** 取消原因 */
  reason: string;
}

// ==================== 采购订单 ====================

/**
 * 采购订单明细行
 */
export interface PurchaseOrderItem {
  /** 明细ID */
  id: string;
  /** 采购单ID */
  purchaseOrderId: string;
  /** SKU ID */
  skuId: string;
  /** SKU编码 */
  skuCode?: string;
  /** SKU名称 */
  skuName?: string;
  /** 商品ID */
  productId?: string;
  /** 商品名称 */
  productName?: string;
  /** 单位 */
  unit?: string;
  /** 采购数量 */
  quantity: number;
  /** 已入库数量 */
  receivedQty?: number;
  /** 采购单价 */
  unitPrice: number;
  /** 行小计金额 */
  amount: number;
  /** 税率 */
  taxRate?: number;
  /** 税额 */
  taxAmount?: number;
  /** 要求到货日期 */
  requestDate?: string;
  /** 备注 */
  remark?: string;
}

/**
 * 采购订单实体
 */
export interface PurchaseOrder {
  /** 采购单ID */
  id: string;
  /** 采购单编号 */
  purchaseOrderNo: string;
  /** 供应商ID */
  supplierId: string;
  /** 供应商名称 */
  supplierName?: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 仓库名称 */
  warehouseName?: string;
  /** 采购员ID */
  purchaserId?: string;
  /** 采购员姓名 */
  purchaserName?: string;
  /** 订单状态：1-草稿 2-已提交 3-已确认 4-部分入库 5-已完成 6-已取消 */
  status: PurchaseOrderStatusEnum;
  /** 审批状态 */
  approvalStatus?: ApprovalStatusEnum;
  /** 支付状态 */
  paymentStatus?: PaymentStatusEnum;
  /** 商品总金额 */
  totalAmount: number;
  /** 订单总金额 */
  orderAmount: number;
  /** 税额 */
  taxAmount?: number;
  /** 已付金额 */
  paidAmount?: number;
  /** 要求到货日期 */
  requestDeliveryDate?: string;
  /** 实际到货日期 */
  actualDeliveryDate?: string;
  /** 审批人ID */
  approvedBy?: string;
  /** 审批人姓名 */
  approvedByName?: string;
  /** 审批时间 */
  approvedAt?: string;
  /** 取消原因 */
  cancelReason?: string;
  /** 备注 */
  remark?: string;
  /** 明细列表（详情接口返回） */
  items?: PurchaseOrderItem[];
  /** 创建时间 */
  createdAt?: string;
  /** 更新时间 */
  updatedAt?: string;
}

/**
 * 采购订单查询参数
 */
export interface PurchaseOrderQuery extends PageParams {
  /** 采购单编号（模糊查询） */
  purchaseOrderNo?: string;
  /** 供应商ID */
  supplierId?: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 采购员ID */
  purchaserId?: string;
  /** 订单状态 */
  status?: PurchaseOrderStatusEnum;
  /** 审批状态 */
  approvalStatus?: ApprovalStatusEnum;
  /** 支付状态 */
  paymentStatus?: PaymentStatusEnum;
  /** 创建时间开始 */
  createdAtStart?: string;
  /** 创建时间结束 */
  createdAtEnd?: string;
}

/**
 * 创建采购订单参数
 */
/** 更新采购订单参数 */
export interface UpdatePurchaseOrderParams {
  /** 采购单ID */
  id: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 要求到货日期 */
  requestDeliveryDate?: string;
  /** 备注 */
  remark?: string;
  /** 版本号 */
  version: number;
}

export interface CreatePurchaseOrderParams {
  /** 供应商ID */
  supplierId: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 要求到货日期 */
  requestDeliveryDate?: string;
  /** 备注 */
  remark?: string;
  /** 采购明细 */
  items: Array<{
    skuId: string;
    quantity: number;
    unitPrice: number;
    requestDate?: string;
    remark?: string;
  }>;
}

// ==================== 退货订单 ====================

/**
 * 退货订单明细行
 */
export interface ReturnOrderItem {
  /** 明细ID */
  id: string;
  /** 退货单ID */
  returnOrderId: string;
  /** SKU ID */
  skuId: string;
  /** SKU编码 */
  skuCode?: string;
  /** SKU名称 */
  skuName?: string;
  /** 单位 */
  unit?: string;
  /** 退货数量 */
  quantity: number;
  /** 已收货数量 */
  receivedQty?: number;
  /** 退货单价 */
  unitPrice: number;
  /** 退货金额 */
  amount: number;
  /** 退货原因 */
  reason?: string;
  /** 备注 */
  remark?: string;
}

/**
 * 退货订单实体
 */
export interface ReturnOrder {
  /** 退货单ID */
  id: string;
  /** 退货单编号 */
  returnOrderNo: string;
  /** 原订单ID */
  orderId?: string;
  /** 原订单编号 */
  orderNo?: string;
  /** 客户ID */
  customerId: string;
  /** 客户名称 */
  customerName?: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 仓库名称 */
  warehouseName?: string;
  /** 退货类型：1-退货 2-换货 */
  returnType: ReturnTypeEnum;
  /** 退货状态：1-草稿 2-已提交 3-已确认 4-已收货 5-已处理 6-已完成 7-已取消 */
  status: ReturnStatusEnum;
  /** 退款状态：1-未退款 2-已退款 */
  refundStatus?: RefundStatusEnum;
  /** 退货总金额 */
  totalAmount: number;
  /** 实退金额 */
  refundAmount?: number;
  /** 退货原因 */
  reason: string;
  /** 处理人ID */
  handlerId?: string;
  /** 处理人姓名 */
  handlerName?: string;
  /** 处理时间 */
  handledAt?: string;
  /** 处理备注 */
  handleRemark?: string;
  /** 备注 */
  remark?: string;
  /** 明细列表（详情接口返回） */
  items?: ReturnOrderItem[];
  /** 创建时间 */
  createdAt?: string;
  /** 更新时间 */
  updatedAt?: string;
}

/**
 * 退货订单查询参数
 */
export interface ReturnOrderQuery extends PageParams {
  /** 退货单编号（模糊查询） */
  returnOrderNo?: string;
  /** 原订单编号（模糊查询） */
  orderNo?: string;
  /** 客户ID */
  customerId?: string;
  /** 退货类型 */
  returnType?: ReturnTypeEnum;
  /** 退货状态 */
  status?: ReturnStatusEnum;
  /** 退款状态 */
  refundStatus?: RefundStatusEnum;
  /** 创建时间开始 */
  createdAtStart?: string;
  /** 创建时间结束 */
  createdAtEnd?: string;
}

/**
 * 创建退货订单参数
 */
export interface CreateReturnOrderParams {
  /** 原订单ID */
  orderId?: string;
  /** 原订单编号 */
  orderNo?: string;
  /** 客户ID */
  customerId: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 退货类型 */
  returnType: ReturnTypeEnum;
  /** 退货原因 */
  reason: string;
  /** 备注 */
  remark?: string;
  /** 退货明细 */
  items: Array<{
    skuId: string;
    quantity: number;
    unitPrice: number;
    reason?: string;
    remark?: string;
  }>;
}
