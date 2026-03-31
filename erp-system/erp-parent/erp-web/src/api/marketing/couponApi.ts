import { get, post, put, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Coupon,
  CouponQuery,
  CreateCouponParams,
  UpdateCouponParams,
  IssueCouponParams,
} from '@/types/marketing';

/** 分页查询优惠券列表 */
export const pageCoupons = (params: CouponQuery) =>
  get<PageResult<Coupon>>('/marketing/coupons', { params });

/** 获取优惠券详情 */
export const getCoupon = (id: string | number) =>
  get<Coupon>(`/marketing/coupons/${id}`);

/** 创建优惠券 */
export const createCoupon = (data: CreateCouponParams) =>
  post<Coupon>('/marketing/coupons', data);

/** 更新优惠券 */
export const updateCoupon = (id: string | number, data: UpdateCouponParams) =>
  put<Coupon>(`/marketing/coupons/${id}`, data);

/** 删除优惠券 */
export const deleteCoupon = (id: string | number) =>
  del<void>(`/marketing/coupons/${id}`);

/** 发放优惠券 */
export const issueCoupon = (id: string | number, data: IssueCouponParams) =>
  post<void>(`/marketing/coupons/${id}/issue`, data);
