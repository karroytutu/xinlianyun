import { get, post, patch } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  ReturnOrder,
  ReturnOrderQuery,
  CreateReturnOrderParams,
} from '@/types/order';

/** 分页查询退货订单列表 */
export const pageReturnOrders = (params: ReturnOrderQuery) =>
  get<PageResult<ReturnOrder>>('/order/return-orders', { params });

/** 获取退货订单详情 */
export const getReturnOrder = (id: string | number) =>
  get<ReturnOrder>(`/order/return-orders/${id}`);

/** 创建退货订单 */
export const createReturnOrder = (data: CreateReturnOrderParams) =>
  post<ReturnOrder>('/order/return-orders', data);

/** 审批退货订单 */
export const approveReturnOrder = (id: string | number) =>
  patch<void>(`/order/return-orders/${id}/approve`);
