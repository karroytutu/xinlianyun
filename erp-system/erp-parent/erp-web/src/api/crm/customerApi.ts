import { get, post, put, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Customer,
  CustomerQuery,
  CreateCustomerParams,
  UpdateCustomerParams,
  CustomerCredit,
} from '@/types/crm';

/** 分页查询客户列表 */
export const pageCustomers = (params: CustomerQuery) =>
  get<PageResult<Customer>>('/crm/customers', { params });

/** 获取客户详情 */
export const getCustomer = (id: string | number) =>
  get<Customer>(`/crm/customers/${id}`);

/** 创建客户 */
export const createCustomer = (data: CreateCustomerParams) =>
  post<Customer>('/crm/customers', data);

/** 更新客户 */
export const updateCustomer = (id: string | number, data: UpdateCustomerParams) =>
  put<Customer>(`/crm/customers/${id}`, data);

/** 删除客户 */
export const deleteCustomer = (id: string | number) =>
  del<void>(`/crm/customers/${id}`);

/** 获取客户信用信息 */
export const getCustomerCredit = (id: string | number) =>
  get<CustomerCredit>(`/crm/customers/${id}/credit`);
