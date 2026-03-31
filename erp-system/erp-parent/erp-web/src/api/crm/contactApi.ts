import { get, post, put, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Contact,
  ContactQuery,
  CreateContactParams,
  UpdateContactParams,
} from '@/types/crm';

/** 分页查询联系人列表 */
export const pageContacts = (params: ContactQuery) =>
  get<PageResult<Contact>>('/crm/contacts', { params });

/** 获取联系人详情 */
export const getContact = (id: string | number) =>
  get<Contact>(`/crm/contacts/${id}`);

/** 创建联系人 */
export const createContact = (data: CreateContactParams) =>
  post<Contact>('/crm/contacts', data);

/** 更新联系人 */
export const updateContact = (id: string | number, data: UpdateContactParams) =>
  put<Contact>(`/crm/contacts/${id}`, data);

/** 删除联系人 */
export const deleteContact = (id: string | number) =>
  del<void>(`/crm/contacts/${id}`);
