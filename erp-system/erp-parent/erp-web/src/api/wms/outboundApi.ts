import { get, post, patch } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  OutboundOrder,
  OutboundOrderQuery,
  CreateOutboundOrderParams,
} from '@/types/wms';

/** 分页查询出库单列表 */
export const pageOutboundOrders = (params: OutboundOrderQuery) =>
  get<PageResult<OutboundOrder>>('/wms/outbound-orders', { params });

/** 获取出库单详情 */
export const getOutboundOrder = (id: string | number) =>
  get<OutboundOrder>(`/wms/outbound-orders/${id}`);

/** 创建出库单 */
export const createOutboundOrder = (data: CreateOutboundOrderParams) =>
  post<OutboundOrder>('/wms/outbound-orders', data);

/** 确认出库 */
export const confirmOutbound = (id: string | number) =>
  patch<void>(`/wms/outbound-orders/${id}/confirm`);
