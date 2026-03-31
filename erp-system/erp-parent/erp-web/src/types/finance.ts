/**
 * 财务管理类型定义
 * 包含应收账款、应付账款、收款记录、付款记录、会计凭证等类型
 */

import type { PageParams } from '@/types/api';

// ==================== 枚举定义 ====================

/**
 * 应收账款类型枚举
 */
export enum ReceivableTypeEnum {
  /** 销售应收 */
  SALES = 1,
  /** 服务应收 */
  SERVICE = 2,
  /** 其他应收 */
  OTHER = 3,
}

/**
 * 应收账款状态枚举
 */
export enum ReceivableStatusEnum {
  /** 待收款 */
  PENDING = 1,
  /** 部分收款 */
  PARTIAL = 2,
  /** 已完成 */
  COMPLETED = 3,
  /** 已逾期 */
  OVERDUE = 4,
  /** 已核销 */
  WRITTEN_OFF = 5,
}

/**
 * 应付账款类型枚举
 */
export enum PayableTypeEnum {
  /** 采购应付 */
  PURCHASE = 1,
  /** 服务应付 */
  SERVICE = 2,
  /** 其他应付 */
  OTHER = 3,
}

/**
 * 应付账款状态枚举
 */
export enum PayableStatusEnum {
  /** 待付款 */
  PENDING = 1,
  /** 部分付款 */
  PARTIAL = 2,
  /** 已完成 */
  COMPLETED = 3,
  /** 已逾期 */
  OVERDUE = 4,
  /** 已核销 */
  WRITTEN_OFF = 5,
}

/**
 * 收款类型枚举
 */
export enum ReceiptTypeEnum {
  /** 销售收款 */
  SALES = 1,
  /** 预收款 */
  ADVANCE = 2,
  /** 其他收款 */
  OTHER = 3,
}

/**
 * 收款方式枚举
 */
export enum ReceiptMethodEnum {
  /** 现金 */
  CASH = 1,
  /** 银行转账 */
  BANK_TRANSFER = 2,
  /** 微信 */
  WECHAT = 3,
  /** 支付宝 */
  ALIPAY = 4,
  /** 支票 */
  CHECK = 5,
}

/**
 * 收款单状态枚举
 */
export enum ReceiptStatusEnum {
  /** 待审核 */
  PENDING = 1,
  /** 已审核 */
  APPROVED = 2,
  /** 已核销 */
  SETTLED = 3,
  /** 已取消 */
  CANCELLED = 4,
}

/**
 * 付款类型枚举
 */
export enum PaymentTypeEnum {
  /** 采购付款 */
  PURCHASE = 1,
  /** 预付款 */
  ADVANCE = 2,
  /** 其他付款 */
  OTHER = 3,
}

/**
 * 付款方式枚举
 */
export enum PaymentMethodEnum {
  /** 现金 */
  CASH = 1,
  /** 银行转账 */
  BANK_TRANSFER = 2,
  /** 支票 */
  CHECK = 3,
}

/**
 * 付款单状态枚举
 */
export enum PaymentStatusEnum {
  /** 草稿 */
  DRAFT = 1,
  /** 待审批 */
  PENDING_APPROVE = 2,
  /** 已审批 */
  APPROVED = 3,
  /** 已付款 */
  PAID = 4,
  /** 已核销 */
  SETTLED = 5,
  /** 已取消 */
  CANCELLED = 6,
}

/**
 * 凭证类型枚举
 */
export enum VoucherTypeEnum {
  /** 收款凭证 */
  RECEIPT = 1,
  /** 付款凭证 */
  PAYMENT = 2,
  /** 转账凭证 */
  TRANSFER = 3,
  /** 销售凭证 */
  SALES = 4,
  /** 采购凭证 */
  PURCHASE = 5,
}

/**
 * 凭证状态枚举
 */
export enum VoucherStatusEnum {
  /** 待审核 */
  PENDING = 1,
  /** 已审核 */
  APPROVED = 2,
  /** 已过账 */
  POSTED = 3,
  /** 已作废 */
  VOIDED = 4,
}

// ==================== 应收账款 ====================

/**
 * 应收账款实体
 */
export interface Receivable {
  /** 应收账款ID */
  id: string;
  /** 应收账款编号 */
  receivableNo: string;
  /** 客户ID */
  customerId: string;
  /** 客户名称 */
  customerName?: string;
  /** 关联订单ID */
  orderId?: string;
  /** 关联订单编号 */
  orderNo?: string;
  /** 关联出库单ID */
  outboundId?: string;
  /** 关联出库单号 */
  outboundNo?: string;
  /** 应收类型：1-销售应收 2-服务应收 3-其他应收 */
  receivableType: ReceivableTypeEnum;
  /** 应收类型名称 */
  receivableTypeName?: string;
  /** 原始金额 */
  originalAmount: number;
  /** 已收金额 */
  receivedAmount: number;
  /** 剩余应收金额 */
  remainingAmount: number;
  /** 折扣金额 */
  discountAmount?: number;
  /** 状态：1-待收款 2-部分收款 3-已完成 4-已逾期 5-已核销 */
  status: ReceivableStatusEnum;
  /** 状态名称 */
  statusName?: string;
  /** 开票日期 */
  billingDate?: string;
  /** 到期日期 */
  dueDate?: string;
  /** 逾期天数 */
  overdueDays?: number;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
  /** 创建人ID */
  createdBy?: string;
}

/**
 * 应收账款查询参数
 */
export interface ReceivableQuery extends PageParams {
  /** 应收账款编号（模糊查询） */
  receivableNo?: string;
  /** 客户ID */
  customerId?: string;
  /** 关键词（客户名称/订单号） */
  keyword?: string;
  /** 应收类型 */
  receivableType?: ReceivableTypeEnum;
  /** 状态 */
  status?: ReceivableStatusEnum;
  /** 逾期状态（1-正常 2-逾期） */
  overdueStatus?: number;
  /** 开票日期开始 */
  startDate?: string;
  /** 开票日期结束 */
  endDate?: string;
}

// ==================== 应付账款 ====================

/**
 * 应付账款实体
 */
export interface Payable {
  /** 应付账款ID */
  id: string;
  /** 应付账款编号 */
  payableNo: string;
  /** 供应商ID */
  supplierId: string;
  /** 供应商名称 */
  supplierName?: string;
  /** 关联采购单ID */
  purchaseOrderId?: string;
  /** 关联采购单编号 */
  purchaseOrderNo?: string;
  /** 关联入库单ID */
  inboundId?: string;
  /** 关联入库单号 */
  inboundNo?: string;
  /** 应付类型：1-采购应付 2-服务应付 3-其他应付 */
  payableType: PayableTypeEnum;
  /** 应付类型名称 */
  payableTypeName?: string;
  /** 原始金额 */
  originalAmount: number;
  /** 已付金额 */
  paidAmount: number;
  /** 剩余应付金额 */
  remainingAmount: number;
  /** 折扣金额 */
  discountAmount?: number;
  /** 状态：1-待付款 2-部分付款 3-已完成 4-已逾期 5-已核销 */
  status: PayableStatusEnum;
  /** 状态名称 */
  statusName?: string;
  /** 开票日期 */
  billingDate?: string;
  /** 到期日期 */
  dueDate?: string;
  /** 逾期天数 */
  overdueDays?: number;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
}

/**
 * 应付账款查询参数
 */
export interface PayableQuery extends PageParams {
  /** 应付账款编号（模糊查询） */
  payableNo?: string;
  /** 供应商ID */
  supplierId?: string;
  /** 关键词（供应商名称/采购单号） */
  keyword?: string;
  /** 应付类型 */
  payableType?: PayableTypeEnum;
  /** 状态 */
  status?: PayableStatusEnum;
  /** 逾期状态（1-正常 2-逾期） */
  overdueStatus?: number;
  /** 开票日期开始 */
  startDate?: string;
  /** 开票日期结束 */
  endDate?: string;
}

// ==================== 收款记录 ====================

/**
 * 收款记录实体
 */
export interface ReceiptRecord {
  /** 收款单ID */
  id: string;
  /** 收款单号 */
  receiptNo: string;
  /** 客户ID */
  customerId: string;
  /** 客户名称 */
  customerName?: string;
  /** 收款类型：1-销售收款 2-预收款 3-其他收款 */
  receiptType: ReceiptTypeEnum;
  /** 收款方式：1-现金 2-银行转账 3-微信 4-支付宝 5-支票 */
  receiptMethod: ReceiptMethodEnum;
  /** 收款账户ID */
  accountId?: string;
  /** 收款账户名称 */
  accountName?: string;
  /** 总收款金额 */
  totalAmount: number;
  /** 已核销金额 */
  settledAmount?: number;
  /** 未核销金额 */
  unsettledAmount?: number;
  /** 状态：1-待审核 2-已审核 3-已核销 4-已取消 */
  status: ReceiptStatusEnum;
  /** 状态名称 */
  statusName?: string;
  /** 收款日期 */
  receiptDate: string;
  /** 关联凭证ID */
  voucherId?: string;
  /** 关联凭证号 */
  voucherNo?: string;
  /** 审核时间 */
  approvedAt?: string;
  /** 审核人ID */
  approvedBy?: string;
  /** 核销时间 */
  settledAt?: string;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
}

/**
 * 收款记录查询参数
 */
export interface ReceiptRecordQuery extends PageParams {
  /** 收款单号（模糊查询） */
  receiptNo?: string;
  /** 客户ID */
  customerId?: string;
  /** 收款类型 */
  receiptType?: ReceiptTypeEnum;
  /** 收款方式 */
  receiptMethod?: ReceiptMethodEnum;
  /** 状态 */
  status?: ReceiptStatusEnum;
  /** 收款日期开始 */
  startDate?: string;
  /** 收款日期结束 */
  endDate?: string;
}

/**
 * 创建收款记录参数
 */
export interface CreateReceiptParams {
  /** 客户ID */
  customerId: string;
  /** 收款类型 */
  receiptType: ReceiptTypeEnum;
  /** 收款方式 */
  receiptMethod: ReceiptMethodEnum;
  /** 收款账户ID */
  accountId?: string;
  /** 总收款金额 */
  totalAmount: number;
  /** 收款日期 */
  receiptDate: string;
  /** 备注 */
  remark?: string;
  /** 核销的应收账款ID列表 */
  receivableIds?: string[];
}

// ==================== 付款记录 ====================

/**
 * 付款记录实体
 */
export interface PaymentRecord {
  /** 付款单ID */
  id: string;
  /** 付款单号 */
  paymentNo: string;
  /** 供应商ID */
  supplierId: string;
  /** 供应商名称 */
  supplierName?: string;
  /** 付款类型：1-采购付款 2-预付款 3-其他付款 */
  paymentType: PaymentTypeEnum;
  /** 付款方式：1-现金 2-银行转账 3-支票 */
  paymentMethod: PaymentMethodEnum;
  /** 付款账户ID */
  accountId?: string;
  /** 付款账户名称 */
  accountName?: string;
  /** 总付款金额 */
  totalAmount: number;
  /** 已核销金额 */
  settledAmount?: number;
  /** 未核销金额 */
  unsettledAmount?: number;
  /** 状态：1-草稿 2-待审批 3-已审批 4-已付款 5-已核销 6-已取消 */
  status: PaymentStatusEnum;
  /** 状态名称 */
  statusName?: string;
  /** 付款日期 */
  paymentDate?: string;
  /** 关联凭证ID */
  voucherId?: string;
  /** 关联凭证号 */
  voucherNo?: string;
  /** 提交时间 */
  submittedAt?: string;
  /** 审批时间 */
  approvedAt?: string;
  /** 审批人ID */
  approvedBy?: string;
  /** 实际付款时间 */
  paidAt?: string;
  /** 核销时间 */
  settledAt?: string;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
}

/**
 * 付款记录查询参数
 */
export interface PaymentRecordQuery extends PageParams {
  /** 付款单号（模糊查询） */
  paymentNo?: string;
  /** 供应商ID */
  supplierId?: string;
  /** 付款类型 */
  paymentType?: PaymentTypeEnum;
  /** 付款方式 */
  paymentMethod?: PaymentMethodEnum;
  /** 状态 */
  status?: PaymentStatusEnum;
  /** 付款日期开始 */
  startDate?: string;
  /** 付款日期结束 */
  endDate?: string;
}

/**
 * 创建付款记录参数
 */
/** 收款单类型别名 */
export type Receipt = ReceiptRecord;

/** 付款单类型别名 */
export type Payment = PaymentRecord;

export interface CreatePaymentParams {
  /** 供应商ID */
  supplierId: string;
  /** 付款类型 */
  paymentType: PaymentTypeEnum;
  /** 付款方式 */
  paymentMethod: PaymentMethodEnum;
  /** 付款账户ID */
  accountId?: string;
  /** 总付款金额 */
  totalAmount: number;
  /** 付款日期 */
  paymentDate?: string;
  /** 备注 */
  remark?: string;
  /** 核销的应付账款ID列表 */
  payableIds?: string[];
}

// ==================== 会计凭证 ====================

/**
 * 凭证分录明细
 */
export interface VoucherEntry {
  /** 分录ID */
  id: string;
  /** 凭证ID */
  voucherId: string;
  /** 序号 */
  entryNo: number;
  /** 科目编码 */
  accountCode: string;
  /** 科目名称 */
  accountName?: string;
  /** 摘要 */
  summary?: string;
  /** 借方金额 */
  debitAmount?: number;
  /** 贷方金额 */
  creditAmount?: number;
  /** 辅助核算类型 */
  auxiliaryType?: string;
  /** 辅助核算ID */
  auxiliaryId?: string;
  /** 辅助核算名称 */
  auxiliaryName?: string;
}

/**
 * 会计凭证实体
 */
export interface Voucher {
  /** 凭证ID */
  id: string;
  /** 凭证号 */
  voucherNo: string;
  /** 凭证类型：1-收款凭证 2-付款凭证 3-转账凭证 4-销售凭证 5-采购凭证 */
  voucherType: VoucherTypeEnum;
  /** 凭证类型名称 */
  voucherTypeName?: string;
  /** 凭证日期 */
  voucherDate: string;
  /** 会计期间（格式：YYYY-MM） */
  accountingPeriod: string;
  /** 来源类型 */
  sourceType?: string;
  /** 来源单据ID */
  sourceId?: string;
  /** 来源单据编号 */
  sourceNo?: string;
  /** 借方总额 */
  totalDebit: number;
  /** 贷方总额 */
  totalCredit: number;
  /** 分录数量 */
  entryCount?: number;
  /** 状态：1-待审核 2-已审核 3-已过账 4-已作废 */
  status: VoucherStatusEnum;
  /** 状态名称 */
  statusName?: string;
  /** 摘要 */
  description?: string;
  /** 审核时间 */
  approvedAt?: string;
  /** 审核人ID */
  approvedBy?: string;
  /** 过账时间 */
  postedAt?: string;
  /** 作废时间 */
  voidedAt?: string;
  /** 作废人ID */
  voidedBy?: string;
  /** 作废原因 */
  voidReason?: string;
  /** 分录列表（详情接口返回） */
  entries?: VoucherEntry[];
  /** 创建时间 */
  createdAt?: string;
}

/**
 * 凭证查询参数
 */
export interface VoucherQuery extends PageParams {
  /** 凭证号（模糊查询） */
  voucherNo?: string;
  /** 凭证类型 */
  voucherType?: VoucherTypeEnum;
  /** 会计期间 */
  accountingPeriod?: string;
  /** 状态 */
  status?: VoucherStatusEnum;
  /** 来源类型 */
  sourceType?: string;
  /** 凭证日期开始 */
  startDate?: string;
  /** 凭证日期结束 */
  endDate?: string;
}
