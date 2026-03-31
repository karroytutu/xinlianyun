import { get, post, put, patch, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  SalesOrder,
  SalesOrderQuery,
  CreateSalesOrderParams,
  UpdateSalesOrderParams,
  RejectOrderParams,
  CancelOrderParams,
} from '@/types/order';

/** 分页查询销售订单列表 */
export const pageSalesOrders = (params: SalesOrderQuery) =>
  get<PageResult<SalesOrder>>('/order/sales-orders', { params });

/** 获取销售订单详情 */
export const getSalesOrder = (id: string | number) =>
  get<SalesOrder>(`/order/sales-orders/${id}`);

/** 创建销售订单 */
export const createSalesOrder = (data: CreateSalesOrderParams) =>
  post<SalesOrder>('/order/sales-orders', data);

/** 更新销售订单 */
export const updateSalesOrder = (id: string | number, data: UpdateSalesOrderParams) =>
  put<SalesOrder>(`/order/sales-orders/${id}`, data);

/** 删除销售订单 */
export const deleteSalesOrder = (id: string | number) =>
  del<void>(`/order/sales-orders/${id}`);

/** 审批销售订单 */
export const approveSalesOrder = (id: string | number) =>
  patch<void>(`/order/sales-orders/${id}/approve`);

/** 驳回销售订单 */
export const rejectSalesOrder = (id: string | number, reason: RejectOrderParams) =>
  patch<void>(`/order/sales-orders/${id}/reject`, reason);

/** 取消销售订单 */
export const cancelSalesOrder = (id: string | number, reason: CancelOrderParams) =>
  patch<void>(`/order/sales-orders/${id}/cancel`, reason);
