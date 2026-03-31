import { get, post, put, patch } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  PurchaseOrder,
  PurchaseOrderQuery,
  CreatePurchaseOrderParams,
  UpdatePurchaseOrderParams,
} from '@/types/order';

/** 分页查询采购订单列表 */
export const pagePurchaseOrders = (params: PurchaseOrderQuery) =>
  get<PageResult<PurchaseOrder>>('/order/purchase-orders', { params });

/** 获取采购订单详情 */
export const getPurchaseOrder = (id: string | number) =>
  get<PurchaseOrder>(`/order/purchase-orders/${id}`);

/** 创建采购订单 */
export const createPurchaseOrder = (data: CreatePurchaseOrderParams) =>
  post<PurchaseOrder>('/order/purchase-orders', data);

/** 更新采购订单 */
export const updatePurchaseOrder = (id: string | number, data: UpdatePurchaseOrderParams) =>
  put<PurchaseOrder>(`/order/purchase-orders/${id}`, data);

/** 审批采购订单 */
export const approvePurchaseOrder = (id: string | number) =>
  patch<void>(`/order/purchase-orders/${id}/approve`);

/** 取消采购订单 */
export const cancelPurchaseOrder = (id: string | number) =>
  patch<void>(`/order/purchase-orders/${id}/cancel`);
