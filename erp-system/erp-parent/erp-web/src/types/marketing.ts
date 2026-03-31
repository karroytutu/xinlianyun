/**
 * 营销管理类型定义
 * 包含促销方案、优惠券、优惠券记录、营销活动等类型
 * 注意：营销模块使用字符串枚举
 */

import type { PageParams } from '@/types/api';

// ==================== 枚举定义（字符串枚举） ====================

/**
 * 促销类型枚举
 */
export enum PromotionTypeEnum {
  /** 特价促销 */
  SPECIAL_PRICE = 'SPECIAL_PRICE',
  /** 满减促销 */
  FULL_REDUCTION = 'FULL_REDUCTION',
  /** 满赠促销 */
  FULL_GIFT = 'FULL_GIFT',
}

/**
 * 促销状态枚举
 */
export enum PromotionStatusEnum {
  /** 草稿 */
  DRAFT = 'DRAFT',
  /** 待审批 */
  PENDING = 'PENDING',
  /** 已审批 */
  APPROVED = 'APPROVED',
  /** 生效中 */
  ACTIVE = 'ACTIVE',
  /** 已暂停 */
  SUSPENDED = 'SUSPENDED',
  /** 已结束 */
  FINISHED = 'FINISHED',
  /** 已拒绝 */
  REJECTED = 'REJECTED',
}

/**
 * 优惠券类型枚举
 */
export enum CouponTypeEnum {
  /** 满减券 */
  FULL_REDUCTION = 'FULL_REDUCTION',
  /** 折扣券 */
  DISCOUNT = 'DISCOUNT',
  /** 现金券 */
  CASH = 'CASH',
  /** 赠品券 */
  GIFT = 'GIFT',
}

/**
 * 优惠券状态枚举
 */
export enum CouponStatusEnum {
  /** 草稿 */
  DRAFT = 'DRAFT',
  /** 待审批 */
  PENDING = 'PENDING',
  /** 已审批 */
  APPROVED = 'APPROVED',
  /** 发放中 */
  RELEASING = 'RELEASING',
  /** 已发放完 */
  ISSUED = 'ISSUED',
  /** 已发完 */
  EXHAUSTED = 'EXHAUSTED',
  /** 已拒绝 */
  REJECTED = 'REJECTED',
}

/**
 * 优惠券记录状态枚举
 */
export enum CouponRecordStatusEnum {
  /** 已发放 */
  ISSUED = 'ISSUED',
  /** 已使用 */
  USED = 'USED',
  /** 已过期 */
  EXPIRED = 'EXPIRED',
}

/**
 * 活动类型枚举
 */
export enum ActivityTypeEnum {
  /** 促销活动 */
  PROMOTION = 'PROMOTION',
  /** 优惠券活动 */
  COUPON = 'COUPON',
  /** 综合活动 */
  COMBINED = 'COMBINED',
}

/**
 * 活动状态枚举
 */
export enum ActivityStatusEnum {
  /** 草稿 */
  DRAFT = 'DRAFT',
  /** 待审批 */
  PENDING = 'PENDING',
  /** 已审批 */
  APPROVED = 'APPROVED',
  /** 进行中 */
  EXECUTING = 'EXECUTING',
  /** 已暂停 */
  SUSPENDED = 'SUSPENDED',
  /** 已结束 */
  FINISHED = 'FINISHED',
  /** 已拒绝 */
  REJECTED = 'REJECTED',
}

// ==================== 促销规则类型 ====================

/**
 * 促销规则配置（满减规则条目）
 */
export interface FullReductionRule {
  /** 满减门槛金额 */
  threshold: number;
  /** 减免金额 */
  reduction: number;
  /** 规则描述 */
  description?: string;
}

/**
 * 促销规则配置（特价规则条目）
 */
export interface SpecialPriceRule {
  /** SKU ID */
  skuId: string;
  /** 特价价格 */
  specialPrice: number;
  /** 最大购买数量 */
  maxQty?: number;
}

/**
 * 促销规则配置（满赠规则条目）
 */
export interface FullGiftRule {
  /** 满足金额 */
  threshold: number;
  /** 赠品SKU ID */
  giftSkuId: string;
  /** 赠品数量 */
  giftQty: number;
}

/**
 * 促销规则配置（JSONB字段）
 */
export interface PromotionRule {
  /** 规则列表（满减/特价/满赠） */
  rules?: Array<FullReductionRule | SpecialPriceRule | FullGiftRule>;
  /** 计算基础：ORDER_AMOUNT-订单金额 SKU_AMOUNT-SKU金额 */
  calculationBasis?: string;
  /** 是否可叠加 */
  stackable?: boolean;
  /** 其他扩展字段 */
  [key: string]: any;
}

// ==================== 促销方案 ====================

/**
 * 促销方案实体
 */
export interface Promotion {
  /** 促销方案ID */
  id: string;
  /** 促销编号 */
  promotionNo: string;
  /** 促销名称 */
  promotionName: string;
  /** 促销类型：SPECIAL_PRICE/FULL_REDUCTION/FULL_GIFT */
  promotionType: PromotionTypeEnum;
  /** 促销类型描述 */
  promotionTypeDesc?: string;
  /** 关联活动ID */
  activityId?: string;
  /** 关联活动名称 */
  activityName?: string;
  /** 促销描述 */
  description?: string;
  /** 规则配置（JSONB） */
  ruleConfig?: PromotionRule;
  /** 开始时间 */
  startTime: string;
  /** 结束时间 */
  endTime: string;
  /** 状态 */
  status: PromotionStatusEnum;
  /** 状态描述 */
  statusDesc?: string;
  /** 适用范围（ALL/SPECIFIC） */
  applicableScope?: string;
  /** 优先级（数值越大优先级越高） */
  priority?: number;
  /** 最大使用次数（null表示不限） */
  maxUsageCount?: number;
  /** 已使用次数 */
  usedCount?: number;
  /** 审批时间 */
  approvedAt?: string;
  /** 审批人名称 */
  approvedByName?: string;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
  /** 创建人名称 */
  createdByName?: string;
  /** 更新时间 */
  updatedAt?: string;
}

/**
 * 促销方案查询参数
 */
export interface PromotionQuery extends PageParams {
  /** 促销编号（模糊查询） */
  promotionNo?: string;
  /** 促销名称（模糊查询） */
  promotionName?: string;
  /** 促销类型 */
  promotionType?: PromotionTypeEnum;
  /** 状态 */
  status?: PromotionStatusEnum;
  /** 开始时间范围-起 */
  startTimeBegin?: string;
  /** 开始时间范围-止 */
  startTimeEnd?: string;
  /** 关联活动ID */
  activityId?: string;
}

/**
 * 创建促销方案参数
 */
export interface CreatePromotionParams {
  /** 促销名称 */
  promotionName: string;
  /** 促销类型 */
  promotionType: PromotionTypeEnum;
  /** 关联活动ID */
  activityId?: string;
  /** 促销描述 */
  description?: string;
  /** 规则配置 */
  ruleConfig?: PromotionRule;
  /** 开始时间 */
  startTime: string;
  /** 结束时间 */
  endTime: string;
  /** 适用范围 */
  applicableScope?: string;
  /** 优先级 */
  priority?: number;
  /** 最大使用次数 */
  maxUsageCount?: number;
  /** 备注 */
  remark?: string;
}

/**
 * 更新促销方案参数
 */
export interface UpdatePromotionParams {
  /** 促销方案ID */
  id: string;
  /** 促销名称 */
  promotionName?: string;
  /** 促销描述 */
  description?: string;
  /** 规则配置 */
  ruleConfig?: PromotionRule;
  /** 开始时间 */
  startTime?: string;
  /** 结束时间 */
  endTime?: string;
  /** 适用范围 */
  applicableScope?: string;
  /** 优先级 */
  priority?: number;
  /** 最大使用次数 */
  maxUsageCount?: number;
  /** 备注 */
  remark?: string;
  /** 版本号（乐观锁） */
  version: number;
}

// ==================== 优惠券 ====================

/**
 * 优惠券实体
 */
export interface Coupon {
  /** 优惠券ID */
  id: string;
  /** 优惠券编号 */
  couponNo: string;
  /** 优惠券名称 */
  couponName: string;
  /** 优惠券类型：FULL_REDUCTION/DISCOUNT/CASH/GIFT */
  couponType: CouponTypeEnum;
  /** 关联促销方案ID */
  promotionId?: string;
  /** 关联活动ID */
  activityId?: string;
  /** 优惠券描述 */
  description?: string;
  /** 优惠值（满减金额/折扣率/现金金额） */
  discountValue: number;
  /** 最低订单金额 */
  minOrderAmount?: number;
  /** 最大优惠金额（折扣券有效） */
  maxDiscountAmount?: number;
  /** 有效期类型（FIXED-固定日期 RELATIVE-领取后N天） */
  validType?: string;
  /** 固定有效期开始日期 */
  validStartDate?: string;
  /** 固定有效期结束日期 */
  validEndDate?: string;
  /** 相对有效期天数 */
  validDays?: number;
  /** 发行总量 */
  totalQuantity?: number;
  /** 已发放数量 */
  issuedQuantity?: number;
  /** 已使用数量 */
  usedQuantity?: number;
  /** 每人限领数量 */
  perLimit?: number;
  /** 适用范围 */
  applyScope?: string;
  /** 状态 */
  status: CouponStatusEnum;
  /** 发放开始时间 */
  issueStartTime?: string;
  /** 发放结束时间 */
  issueEndTime?: string;
  /** 审批时间 */
  approvedAt?: string;
  /** 审批人名称 */
  approvedByName?: string;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
}

/**
 * 优惠券查询参数
 */
export interface CouponQuery extends PageParams {
  /** 优惠券编号（模糊查询） */
  couponNo?: string;
  /** 优惠券名称（模糊查询） */
  couponName?: string;
  /** 优惠券类型 */
  couponType?: CouponTypeEnum;
  /** 状态 */
  status?: CouponStatusEnum;
  /** 关联活动ID */
  activityId?: string;
}

/**
 * 创建优惠券参数
 */
/** 更新优惠券参数 */
export interface UpdateCouponParams {
  /** 优惠券ID */
  id: string;
  /** 优惠券名称 */
  couponName?: string;
  /** 优惠券描述 */
  description?: string;
  /** 优惠值 */
  discountValue?: number;
  /** 最低订单金额 */
  minOrderAmount?: number;
  /** 最大优惠金额 */
  maxDiscountAmount?: number;
  /** 有效期类型 */
  validType?: string;
  /** 固定有效期开始日期 */
  validStartDate?: string;
  /** 固定有效期结束日期 */
  validEndDate?: string;
  /** 相对有效期天数 */
  validDays?: number;
  /** 发行总量 */
  totalQuantity?: number;
  /** 每人限领数量 */
  perLimit?: number;
  /** 适用范围 */
  applyScope?: string;
  /** 发放开始时间 */
  issueStartTime?: string;
  /** 发放结束时间 */
  issueEndTime?: string;
  /** 备注 */
  remark?: string;
  /** 版本号 */
  version: number;
}

/** 发放优惠券参数 */
export interface IssueCouponParams {
  /** 目标类型 */
  targetType?: string;
  /** 目标ID列表 */
  targetIds?: string[];
  /** 客户ID列表 */
  customerIds?: string[];
  /** 发放数量（每人） */
  quantity?: number;
  /** 发放原因 */
  reason?: string;
}

export interface CreateCouponParams {
  /** 优惠券名称 */
  couponName: string;
  /** 优惠券类型 */
  couponType: CouponTypeEnum;
  /** 关联促销方案ID */
  promotionId?: string;
  /** 关联活动ID */
  activityId?: string;
  /** 优惠券描述 */
  description?: string;
  /** 优惠值 */
  discountValue: number;
  /** 最低订单金额 */
  minOrderAmount?: number;
  /** 最大优惠金额 */
  maxDiscountAmount?: number;
  /** 有效期类型 */
  validType?: string;
  /** 固定有效期开始日期 */
  validStartDate?: string;
  /** 固定有效期结束日期 */
  validEndDate?: string;
  /** 相对有效期天数 */
  validDays?: number;
  /** 发行总量 */
  totalQuantity?: number;
  /** 每人限领数量 */
  perLimit?: number;
  /** 适用范围 */
  applyScope?: string;
  /** 发放开始时间 */
  issueStartTime?: string;
  /** 发放结束时间 */
  issueEndTime?: string;
  /** 备注 */
  remark?: string;
}

// ==================== 优惠券发放/使用记录 ====================

/**
 * 优惠券发放/使用记录实体
 */
export interface CouponRecord {
  /** 记录ID */
  id: string;
  /** 优惠券记录号 */
  couponNo: string;
  /** 优惠券ID */
  couponId: string;
  /** 优惠券名称 */
  couponName?: string;
  /** 客户ID */
  customerId: string;
  /** 客户名称 */
  customerName?: string;
  /** 状态：ISSUED/USED/EXPIRED */
  status: CouponRecordStatusEnum;
  /** 优惠值 */
  discountValue?: number;
  /** 最低订单金额 */
  minOrderAmount?: number;
  /** 最大优惠金额 */
  maxDiscountAmount?: number;
  /** 有效期开始时间 */
  validStartTime?: string;
  /** 有效期结束时间 */
  validEndTime?: string;
  /** 发放时间 */
  issuedAt?: string;
  /** 发放人ID */
  issuedBy?: string;
  /** 发放类型（MANUAL-手动 AUTO-自动 ACTIVITY-活动） */
  issueType?: string;
  /** 关联活动ID */
  activityId?: string;
  /** 使用时间 */
  usedAt?: string;
  /** 使用人ID */
  usedBy?: string;
  /** 使用订单号 */
  orderNo?: string;
  /** 订单金额 */
  orderAmount?: number;
  /** 实际优惠金额 */
  discountAmount?: number;
}

/**
 * 优惠券记录查询参数
 */
export interface CouponRecordQuery extends PageParams {
  /** 优惠券ID */
  couponId?: string;
  /** 客户ID */
  customerId?: string;
  /** 状态 */
  status?: CouponRecordStatusEnum;
  /** 发放时间开始 */
  issuedAtStart?: string;
  /** 发放时间结束 */
  issuedAtEnd?: string;
}

// ==================== 营销活动 ====================

/**
 * 营销活动实体
 */
export interface Activity {
  /** 活动ID */
  id: string;
  /** 活动编号 */
  activityNo: string;
  /** 活动名称 */
  activityName: string;
  /** 活动类型：PROMOTION/COUPON/COMBINED */
  activityType: ActivityTypeEnum;
  /** 活动类型描述 */
  activityTypeDesc?: string;
  /** 活动描述 */
  description?: string;
  /** 开始时间 */
  startTime: string;
  /** 结束时间 */
  endTime: string;
  /** 状态 */
  status: ActivityStatusEnum;
  /** 状态描述 */
  statusDesc?: string;
  /** 活动预算 */
  budget?: number;
  /** 已使用预算 */
  usedBudget?: number;
  /** 目标客户范围 */
  targetCustomerScope?: string;
  /** 关联促销方案ID列表 */
  promotionIds?: string[];
  /** 关联优惠券ID列表 */
  couponIds?: string[];
  /** KPI目标 */
  kpiTarget?: number;
  /** KPI实际值 */
  kpiActual?: number;
  /** 审批时间 */
  approvedAt?: string;
  /** 审批人名称 */
  approvedByName?: string;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
  /** 创建人名称 */
  createdByName?: string;
}

/**
 * 营销活动查询参数
 */
export interface ActivityQuery extends PageParams {
  /** 活动编号（模糊查询） */
  activityNo?: string;
  /** 活动名称（模糊查询） */
  activityName?: string;
  /** 活动类型 */
  activityType?: ActivityTypeEnum;
  /** 状态 */
  status?: ActivityStatusEnum;
  /** 开始时间范围-起 */
  startTimeBegin?: string;
  /** 开始时间范围-止 */
  startTimeEnd?: string;
}

/**
 * 创建营销活动参数
 */
export interface CreateActivityParams {
  /** 活动名称 */
  activityName: string;
  /** 活动类型 */
  activityType: ActivityTypeEnum;
  /** 活动描述 */
  description?: string;
  /** 开始时间 */
  startTime: string;
  /** 结束时间 */
  endTime: string;
  /** 活动预算 */
  budget?: number;
  /** 目标客户范围 */
  targetCustomerScope?: string;
  /** 关联促销方案ID列表 */
  promotionIds?: string[];
  /** 关联优惠券ID列表 */
  couponIds?: string[];
  /** KPI目标 */
  kpiTarget?: number;
  /** 备注 */
  remark?: string;
}
