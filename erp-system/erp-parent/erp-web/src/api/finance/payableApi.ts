import { get, post } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Payable,
  PayableQuery,
  CreatePaymentParams,
  Payment,
} from '@/types/finance';

/** 分页查询应付列表 */
export const pagePayables = (params: PayableQuery) =>
  get<PageResult<Payable>>('/finance/payables', { params });

/** 获取应付详情 */
export const getPayable = (id: string | number) =>
  get<Payable>(`/finance/payables/${id}`);

/** 创建付款单 */
export const createPayment = (data: CreatePaymentParams) =>
  post<Payment>('/finance/payables/payments', data);
