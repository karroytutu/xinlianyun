import { get, post, put } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Visit,
  VisitQuery,
  CreateVisitParams,
} from '@/types/crm';

/** 分页查询拜访记录列表 */
export const pageVisits = (params: VisitQuery) =>
  get<PageResult<Visit>>('/crm/visits', { params });

/** 获取拜访记录详情 */
export const getVisit = (id: string | number) =>
  get<Visit>(`/crm/visits/${id}`);

/** 创建拜访记录 */
export const createVisit = (data: CreateVisitParams) =>
  post<Visit>('/crm/visits', data);

/** 更新拜访记录 */
export const updateVisit = (id: string | number, data: Partial<CreateVisitParams>) =>
  put<Visit>(`/crm/visits/${id}`, data);
