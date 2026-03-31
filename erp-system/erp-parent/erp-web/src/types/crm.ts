/**
 * 客户关系管理（CRM）类型定义
 * 包含客户、联系人、拜访记录、投诉工单等类型
 */

import type { PageParams } from '@/types/api';

// ==================== 枚举定义 ====================

/**
 * 客户类型枚举
 */
export enum CustomerTypeEnum {
  /** 超市 */
  SUPERMARKET = 1,
  /** 便利店 */
  CONVENIENCE = 2,
  /** 二批商 */
  DISTRIBUTOR = 3,
  /** KA客户 */
  KA = 4,
}

/**
 * 客户状态枚举
 */
export enum CustomerStatusEnum {
  /** 潜在客户 */
  POTENTIAL = 1,
  /** 正式客户 */
  FORMAL = 2,
  /** 停用 */
  DISABLED = 3,
  /** 黑名单 */
  BLACKLIST = 4,
}

/**
 * 拜访类型枚举
 */
export enum VisitTypeEnum {
  /** 上门拜访 */
  ON_SITE = 1,
  /** 电话沟通 */
  PHONE = 2,
  /** 微信沟通 */
  WECHAT = 3,
}

/**
 * 拜访目的枚举
 */
export enum VisitPurposeEnum {
  /** 日常维护 */
  ROUTINE = 1,
  /** 新品推介 */
  NEW_PRODUCT = 2,
  /** 投诉处理 */
  COMPLAINT = 3,
  /** 催款回款 */
  COLLECTION = 4,
  /** 其他 */
  OTHER = 5,
}

/**
 * 投诉类型枚举
 */
export enum ComplaintTypeEnum {
  /** 产品质量 */
  PRODUCT_QUALITY = 1,
  /** 服务质量 */
  SERVICE_QUALITY = 2,
}

/**
 * 投诉分类枚举
 */
export enum ComplaintCategoryEnum {
  /** 商品损坏 */
  PRODUCT_DAMAGED = 1,
  /** 配送延迟 */
  DELIVERY_DELAY = 2,
  /** 发错商品 */
  WRONG_PRODUCT = 3,
  /** 服务态度 */
  SERVICE_ATTITUDE = 4,
  /** 其他 */
  OTHER = 5,
}

/**
 * 投诉优先级枚举
 */
export enum ComplaintPriorityEnum {
  /** 低 */
  LOW = 1,
  /** 中 */
  MEDIUM = 2,
  /** 高 */
  HIGH = 3,
}

/**
 * 投诉状态枚举
 */
export enum ComplaintStatusEnum {
  /** 待处理 */
  PENDING = 1,
  /** 处理中 */
  PROCESSING = 2,
  /** 已处理 */
  PROCESSED = 3,
  /** 已关闭 */
  CLOSED = 4,
}

// ==================== 实体类型定义 ====================

/**
 * 客户实体
 */
export interface Customer {
  /** 客户ID（Snowflake） */
  id: string;
  /** 客户编码 */
  customerCode: string;
  /** 客户名称 */
  customerName: string;
  /** 客户类型：1-超市 2-便利店 3-二批商 4-KA客户 */
  customerType: CustomerTypeEnum;
  /** 客户状态：1-潜在 2-正式 3-停用 4-黑名单 */
  status: CustomerStatusEnum;
  /** 信用额度 */
  creditLimit: number;
  /** 已用信用额度 */
  creditUsed: number;
  /** 可用信用额度 */
  availableCredit: number;
  /** 账期（天） */
  paymentDays: number;
  /** 销售员ID */
  salespersonId?: string;
  /** 销售员姓名 */
  salespersonName?: string;
  /** 省份 */
  province?: string;
  /** 城市 */
  city?: string;
  /** 区/县 */
  district?: string;
  /** 详细地址 */
  address?: string;
  /** 联系电话 */
  phone?: string;
  /** 传真 */
  fax?: string;
  /** 邮箱 */
  email?: string;
  /** 营业执照号 */
  businessLicense?: string;
  /** 税号 */
  taxNumber?: string;
  /** 开户行 */
  bankName?: string;
  /** 银行账号 */
  bankAccount?: string;
  /** 累计订单数 */
  totalOrderCount: number;
  /** 累计订单金额 */
  totalOrderAmount: number;
  /** 累计已付金额 */
  totalPaidAmount: number;
  /** 最后下单时间 */
  lastOrderTime?: string;
  /** 最后付款时间 */
  lastPaymentTime?: string;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
  /** 更新时间 */
  updatedAt?: string;
}

/**
 * 客户查询参数
 */
export interface CustomerQuery extends PageParams {
  /** 客户编码（模糊查询） */
  customerCode?: string;
  /** 客户名称（模糊查询） */
  customerName?: string;
  /** 客户类型 */
  customerType?: CustomerTypeEnum;
  /** 客户状态 */
  status?: CustomerStatusEnum;
  /** 销售员ID */
  salespersonId?: string;
  /** 省份 */
  province?: string;
  /** 城市 */
  city?: string;
  /** 创建时间开始 */
  createdAtStart?: string;
  /** 创建时间结束 */
  createdAtEnd?: string;
}

/**
 * 创建客户参数
 */
export interface CreateCustomerParams {
  /** 客户名称 */
  customerName: string;
  /** 客户类型 */
  customerType: CustomerTypeEnum;
  /** 信用额度 */
  creditLimit?: number;
  /** 账期（天） */
  paymentDays?: number;
  /** 销售员ID */
  salespersonId?: string;
  /** 省份 */
  province?: string;
  /** 城市 */
  city?: string;
  /** 区/县 */
  district?: string;
  /** 详细地址 */
  address?: string;
  /** 联系电话 */
  phone?: string;
  /** 传真 */
  fax?: string;
  /** 邮箱 */
  email?: string;
  /** 营业执照号 */
  businessLicense?: string;
  /** 税号 */
  taxNumber?: string;
  /** 开户行 */
  bankName?: string;
  /** 银行账号 */
  bankAccount?: string;
  /** 备注 */
  remark?: string;
}

/**
 * 更新客户参数
 */
export interface UpdateCustomerParams {
  /** 客户ID */
  id: string;
  /** 客户名称 */
  customerName?: string;
  /** 客户类型 */
  customerType?: CustomerTypeEnum;
  /** 客户状态 */
  status?: CustomerStatusEnum;
  /** 信用额度 */
  creditLimit?: number;
  /** 账期（天） */
  paymentDays?: number;
  /** 销售员ID */
  salespersonId?: string;
  /** 省份 */
  province?: string;
  /** 城市 */
  city?: string;
  /** 区/县 */
  district?: string;
  /** 详细地址 */
  address?: string;
  /** 联系电话 */
  phone?: string;
  /** 传真 */
  fax?: string;
  /** 邮箱 */
  email?: string;
  /** 营业执照号 */
  businessLicense?: string;
  /** 税号 */
  taxNumber?: string;
  /** 开户行 */
  bankName?: string;
  /** 银行账号 */
  bankAccount?: string;
  /** 备注 */
  remark?: string;
  /** 版本号（乐观锁） */
  version: number;
}

// ==================== 联系人 ====================

/**
 * 客户联系人实体
 */
export interface Contact {
  /** 联系人ID */
  id: string;
  /** 客户ID */
  customerId: string;
  /** 客户名称 */
  customerName?: string;
  /** 联系人姓名 */
  contactName: string;
  /** 职位 */
  position?: string;
  /** 固定电话 */
  phone?: string;
  /** 手机号 */
  mobile?: string;
  /** 邮箱 */
  email?: string;
  /** 微信 */
  wechat?: string;
  /** 是否默认联系人：1-是 0-否 */
  isDefault: number;
  /** 是否决策人：1-是 0-否 */
  isDecisionMaker: number;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
}

/**
 * 联系人查询参数
 */
export interface ContactQuery extends PageParams {
  /** 客户ID */
  customerId?: string;
  /** 联系人姓名（模糊查询） */
  contactName?: string;
  /** 手机号 */
  mobile?: string;
  /** 是否默认 */
  isDefault?: number;
}

/**
 * 创建联系人参数
 */
export interface CreateContactParams {
  /** 客户ID */
  customerId: string;
  /** 联系人姓名 */
  contactName: string;
  /** 职位 */
  position?: string;
  /** 固定电话 */
  phone?: string;
  /** 手机号 */
  mobile?: string;
  /** 邮箱 */
  email?: string;
  /** 微信 */
  wechat?: string;
  /** 是否默认联系人 */
  isDefault?: number;
  /** 是否决策人 */
  isDecisionMaker?: number;
  /** 备注 */
  remark?: string;
}

/**
 * 更新联系人参数
 */
export interface UpdateContactParams {
  /** 联系人ID */
  id: string;
  /** 联系人姓名 */
  contactName?: string;
  /** 职位 */
  position?: string;
  /** 固定电话 */
  phone?: string;
  /** 手机号 */
  mobile?: string;
  /** 邮箱 */
  email?: string;
  /** 微信 */
  wechat?: string;
  /** 是否默认联系人 */
  isDefault?: number;
  /** 是否决策人 */
  isDecisionMaker?: number;
  /** 备注 */
  remark?: string;
}

// ==================== 拜访记录 ====================

/**
 * 拜访记录实体
 */
export interface Visit {
  /** 拜访记录ID */
  id: string;
  /** 客户ID */
  customerId: string;
  /** 客户名称 */
  customerName?: string;
  /** 销售员ID */
  salespersonId: string;
  /** 销售员姓名 */
  salespersonName?: string;
  /** 拜访类型：1-上门拜访 2-电话沟通 3-微信沟通 */
  visitType: VisitTypeEnum;
  /** 拜访时间 */
  visitTime: string;
  /** 拜访时长（分钟） */
  visitDuration?: number;
  /** 拜访目的：1-日常维护 2-新品推介 3-投诉处理 4-催款回款 5-其他 */
  visitPurpose?: VisitPurposeEnum;
  /** 拜访内容 */
  content?: string;
  /** 拜访结果 */
  result?: string;
  /** 下次行动计划 */
  nextAction?: string;
  /** 下次拜访时间 */
  nextVisitTime?: string;
  /** 现场照片（JSON数组） */
  photos?: string[];
  /** 位置信息 */
  location?: string;
  /** 纬度 */
  latitude?: number;
  /** 经度 */
  longitude?: number;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
}

/**
 * 拜访记录查询参数
 */
export interface VisitQuery extends PageParams {
  /** 客户ID */
  customerId?: string;
  /** 销售员ID */
  salespersonId?: string;
  /** 拜访类型 */
  visitType?: VisitTypeEnum;
  /** 拜访目的 */
  visitPurpose?: VisitPurposeEnum;
  /** 拜访时间开始 */
  visitTimeStart?: string;
  /** 拜访时间结束 */
  visitTimeEnd?: string;
}

/**
 * 创建拜访记录参数
 */
export interface CreateVisitParams {
  /** 客户ID */
  customerId: string;
  /** 拜访类型 */
  visitType: VisitTypeEnum;
  /** 拜访时间 */
  visitTime: string;
  /** 拜访时长（分钟） */
  visitDuration?: number;
  /** 拜访目的 */
  visitPurpose?: VisitPurposeEnum;
  /** 拜访内容 */
  content?: string;
  /** 拜访结果 */
  result?: string;
  /** 下次行动计划 */
  nextAction?: string;
  /** 下次拜访时间 */
  nextVisitTime?: string;
  /** 现场照片 */
  photos?: string[];
  /** 位置信息 */
  location?: string;
  /** 纬度 */
  latitude?: number;
  /** 经度 */
  longitude?: number;
  /** 备注 */
  remark?: string;
}

// ==================== 投诉工单 ====================

/**
 * 投诉工单实体
 */
export interface Complaint {
  /** 投诉工单ID */
  id: string;
  /** 投诉工单号 */
  complaintNo: string;
  /** 客户ID */
  customerId: string;
  /** 客户名称 */
  customerName?: string;
  /** 联系人姓名 */
  contactName?: string;
  /** 联系电话 */
  contactPhone?: string;
  /** 投诉类型：1-产品质量 2-服务质量 */
  complaintType: ComplaintTypeEnum;
  /** 投诉分类：1-商品损坏 2-配送延迟 3-发错商品 4-服务态度 5-其他 */
  complaintCategory?: ComplaintCategoryEnum;
  /** 优先级：1-低 2-中 3-高 */
  priority: ComplaintPriorityEnum;
  /** 状态：1-待处理 2-处理中 3-已处理 4-已关闭 */
  status: ComplaintStatusEnum;
  /** 投诉标题 */
  title: string;
  /** 投诉内容 */
  content: string;
  /** 关联订单ID */
  orderId?: string;
  /** 关联订单号 */
  orderNo?: string;
  /** 关联商品ID */
  productId?: string;
  /** 关联商品名称 */
  productName?: string;
  /** 附件（JSON数组） */
  attachments?: string[];
  /** 处理人ID */
  handlerId?: string;
  /** 处理人姓名 */
  handlerName?: string;
  /** 处理时间 */
  handleTime?: string;
  /** 处理结果 */
  handleResult?: string;
  /** 处理附件 */
  handleAttachments?: string[];
  /** 客户满意度：1-5星 */
  satisfaction?: number;
  /** 客户反馈 */
  feedback?: string;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
  /** 更新时间 */
  updatedAt?: string;
}

/**
 * 投诉工单查询参数
 */
export interface ComplaintQuery extends PageParams {
  /** 投诉工单号（模糊查询） */
  complaintNo?: string;
  /** 客户ID */
  customerId?: string;
  /** 投诉类型 */
  complaintType?: ComplaintTypeEnum;
  /** 优先级 */
  priority?: ComplaintPriorityEnum;
  /** 状态 */
  status?: ComplaintStatusEnum;
  /** 处理人ID */
  handlerId?: string;
  /** 创建时间开始 */
  createdAtStart?: string;
  /** 创建时间结束 */
  createdAtEnd?: string;
}

/**
 * 创建投诉工单参数
 */
export interface CreateComplaintParams {
  /** 客户ID */
  customerId: string;
  /** 联系人姓名 */
  contactName?: string;
  /** 联系电话 */
  contactPhone?: string;
  /** 投诉类型 */
  complaintType: ComplaintTypeEnum;
  /** 投诉分类 */
  complaintCategory?: ComplaintCategoryEnum;
  /** 优先级 */
  priority: ComplaintPriorityEnum;
  /** 投诉标题 */
  title: string;
  /** 投诉内容 */
  content: string;
  /** 关联订单ID */
  orderId?: string;
  /** 关联订单号 */
  orderNo?: string;
  /** 关联商品ID */
  productId?: string;
  /** 关联商品名称 */
  productName?: string;
  /** 附件 */
  attachments?: string[];
  /** 备注 */
  remark?: string;
}

// ==================== 信用额度 ====================

/**
 * 客户信用额度信息
 */
export interface CustomerCredit {
  /** 客户ID */
  customerId: string;
  /** 客户名称 */
  customerName: string;
  /** 信用额度 */
  creditLimit: number;
  /** 已用信用额度 */
  creditUsed: number;
  /** 可用信用额度 */
  availableCredit: number;
  /** 账期（天） */
  paymentDays: number;
}
