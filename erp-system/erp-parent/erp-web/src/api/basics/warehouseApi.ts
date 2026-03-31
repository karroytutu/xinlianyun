import { get, post, put, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Warehouse,
  WarehouseQuery,
  CreateWarehouseParams,
  UpdateWarehouseParams,
} from '@/types/basics';

/** 分页查询仓库列表 */
export const pageWarehouses = (params: WarehouseQuery) =>
  get<PageResult<Warehouse>>('/basics/warehouses', { params });

/** 查询所有仓库列表 */
export const listAllWarehouses = () =>
  get<Warehouse[]>('/basics/warehouses/all');

/** 获取仓库详情 */
export const getWarehouse = (id: string | number) =>
  get<Warehouse>(`/basics/warehouses/${id}`);

/** 创建仓库 */
export const createWarehouse = (data: CreateWarehouseParams) =>
  post<Warehouse>('/basics/warehouses', data);

/** 更新仓库 */
export const updateWarehouse = (id: string | number, data: UpdateWarehouseParams) =>
  put<Warehouse>(`/basics/warehouses/${id}`, data);

/** 删除仓库 */
export const deleteWarehouse = (id: string | number) =>
  del<void>(`/basics/warehouses/${id}`);
