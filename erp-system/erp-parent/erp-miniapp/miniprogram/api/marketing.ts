import { get, post } from '../utils/request';
import config from '../config/index';

/** 优惠券查询参数 */
interface CouponListParams {
  page?: number;
  size?: number;
}

/** 优惠券信息 */
export interface ICoupon {
  id: number | string;
  couponCode: string;
  couponName: string;
  couponType: number; // 1-满减 2-折扣 3-免运费
  couponTypeText: string;
  discountAmount?: number;
  discountRate?: number;
  minOrderAmount: number;
  expireAt: string;
  status: number; // 0-未使用 1-已使用 2-已过期
}

/** 促销活动信息 */
interface IPromotion {
  id: number | string;
  promotionName: string;
  promotionType: number;
  description: string;
  startTime: string;
  endTime: string;
}

/** 获取可领取优惠券列表 */
export function getCoupons(params: CouponListParams = {}) {
  return get<IPageResult<ICoupon>>('/coupons', {
    page: params.page ?? 1,
    size: params.size ?? config.defaultPageSize,
    ...params,
  });
}

/** 领取优惠券 */
export function claimCoupon(couponId: number | string) {
  return post(`/coupons/${couponId}/claim`, {});
}

/** 获取我的优惠券列表 */
export function getMyCoupons(status?: string) {
  return get<ICoupon[]>('/coupons/mine', status !== undefined ? { status } : {});
}

/** 获取促销活动列表 */
export function getPromotions() {
  return get<IPromotion[]>('/promotions');
}

/** 根据订单金额计算可用优惠券 */
export function getAvailableCoupons(orderAmount: number) {
  return get<ICoupon[]>('/coupons/available', { orderAmount });
}
