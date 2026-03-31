import { get, post } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Receivable,
  ReceivableQuery,
  CreateReceiptParams,
  Receipt,
} from '@/types/finance';

/** 分页查询应收列表 */
export const pageReceivables = (params: ReceivableQuery) =>
  get<PageResult<Receivable>>('/finance/receivables', { params });

/** 获取应收详情 */
export const getReceivable = (id: string | number) =>
  get<Receivable>(`/finance/receivables/${id}`);

/** 创建收款单 */
export const createReceipt = (data: CreateReceiptParams) =>
  post<Receipt>('/finance/receivables/receipts', data);
