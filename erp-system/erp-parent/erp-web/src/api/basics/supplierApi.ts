import { get, post, put, patch, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Supplier,
  SupplierQuery,
  CreateSupplierParams,
  UpdateSupplierParams,
} from '@/types/basics';

/** 分页查询供应商列表 */
export const pageSuppliers = (params: SupplierQuery) =>
  get<PageResult<Supplier>>('/basics/suppliers', { params });

/** 获取供应商详情 */
export const getSupplier = (id: string | number) =>
  get<Supplier>(`/basics/suppliers/${id}`);

/** 创建供应商 */
export const createSupplier = (data: CreateSupplierParams) =>
  post<Supplier>('/basics/suppliers', data);

/** 更新供应商 */
export const updateSupplier = (id: string | number, data: UpdateSupplierParams) =>
  put<Supplier>(`/basics/suppliers/${id}`, data);

/** 删除供应商 */
export const deleteSupplier = (id: string | number) =>
  del<void>(`/basics/suppliers/${id}`);

/** 更新供应商状态 */
export const updateSupplierStatus = (id: string | number, status: number) =>
  patch<void>(`/basics/suppliers/${id}/status`, { status });
