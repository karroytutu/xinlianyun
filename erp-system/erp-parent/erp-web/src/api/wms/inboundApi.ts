import { get, post, patch } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  InboundOrder,
  InboundOrderQuery,
  CreateInboundOrderParams,
} from '@/types/wms';

/** 分页查询入库单列表 */
export const pageInboundOrders = (params: InboundOrderQuery) =>
  get<PageResult<InboundOrder>>('/wms/inbound-orders', { params });

/** 获取入库单详情 */
export const getInboundOrder = (id: string | number) =>
  get<InboundOrder>(`/wms/inbound-orders/${id}`);

/** 创建入库单 */
export const createInboundOrder = (data: CreateInboundOrderParams) =>
  post<InboundOrder>('/wms/inbound-orders', data);

/** 确认入库 */
export const confirmInbound = (id: string | number) =>
  patch<void>(`/wms/inbound-orders/${id}/confirm`);
