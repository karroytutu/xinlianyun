import { get, post, put, patch, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Promotion,
  PromotionQuery,
  CreatePromotionParams,
  UpdatePromotionParams,
} from '@/types/marketing';

/** 分页查询促销活动列表 */
export const pagePromotions = (params: PromotionQuery) =>
  get<PageResult<Promotion>>('/marketing/promotions', { params });

/** 获取促销活动详情 */
export const getPromotion = (id: string | number) =>
  get<Promotion>(`/marketing/promotions/${id}`);

/** 创建促销活动 */
export const createPromotion = (data: CreatePromotionParams) =>
  post<Promotion>('/marketing/promotions', data);

/** 更新促销活动 */
export const updatePromotion = (id: string | number, data: UpdatePromotionParams) =>
  put<Promotion>(`/marketing/promotions/${id}`, data);

/** 删除促销活动 */
export const deletePromotion = (id: string | number) =>
  del<void>(`/marketing/promotions/${id}`);

/** 更新促销活动状态 */
export const updatePromotionStatus = (id: string | number, status: number) =>
  patch<void>(`/marketing/promotions/${id}/status`, { status });
