import { get, post, patch } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Complaint,
  ComplaintQuery,
  CreateComplaintParams,
} from '@/types/crm';

/** 分页查询投诉工单列表 */
export const pageComplaints = (params: ComplaintQuery) =>
  get<PageResult<Complaint>>('/crm/complaints', { params });

/** 获取投诉工单详情 */
export const getComplaint = (id: string | number) =>
  get<Complaint>(`/crm/complaints/${id}`);

/** 创建投诉工单 */
export const createComplaint = (data: CreateComplaintParams) =>
  post<Complaint>('/crm/complaints', data);

/** 处理投诉工单 */
export const handleComplaint = (id: string | number, data: { handleResult: string }) =>
  patch<Complaint>(`/crm/complaints/${id}/handle`, data);
