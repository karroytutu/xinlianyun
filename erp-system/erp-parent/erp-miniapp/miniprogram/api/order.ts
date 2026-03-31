import { get, post, put } from '../utils/request';
import config from '../config/index';

/** 创建订单参数 */
interface CreateOrderParams {
  addressId: number | string;
  receiverName: string;
  receiverPhone: string;
  province?: string;
  city?: string;
  district?: string;
  detailAddress: string;
  items: Array<{
    skuId: number | string;
    quantity: number;
  }>;
  couponId?: number | string;
  remark?: string;
}

/** 订单列表查询参数 */
interface OrderListParams {
  status?: string;
  page?: number;
  size?: number;
}

/** 获取订单列表 */
export function getOrders(params: OrderListParams = {}) {
  return get<IPageResult<IOrder>>('/orders', {
    page: params.page ?? 1,
    size: params.size ?? config.defaultPageSize,
    ...params,
  });
}

/** 获取订单详情 */
export function getOrderDetail(orderId: number | string) {
  return get<IOrder>(`/orders/${orderId}`);
}

/** 创建订单 */
export function createOrder(params: CreateOrderParams) {
  return post<{ orderId: number | string; orderNo: string }>(
    '/orders',
    params,
    { showLoading: true, loadingText: '提交中...' }
  );
}

/** 取消订单 */
export function cancelOrder(orderId: number | string, reason?: string) {
  return put(`/orders/${orderId}/cancel`, { reason });
}

/** 确认收货 */
export function confirmReceipt(orderId: number | string) {
  return post(`/orders/${orderId}/confirm-receipt`, {});
}

/** 获取订单数量统计 */
export function getOrderCount() {
  return get<IOrderCount>('/orders/count', {}, { showLoading: false });
}
