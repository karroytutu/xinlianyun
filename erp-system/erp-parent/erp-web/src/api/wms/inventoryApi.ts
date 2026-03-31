import { get } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Inventory,
  InventoryQuery,
  InventoryRecord,
  InventoryRecordQuery,
} from '@/types/wms';

/** 分页查询库存列表 */
export const pageInventory = (params: InventoryQuery) =>
  get<PageResult<Inventory>>('/wms/inventory', { params });

/** 根据SKU获取库存 */
export const getInventoryBySku = (skuId: string | number) =>
  get<Inventory>(`/wms/inventory/sku/${skuId}`);

/** 查询库存变动记录 */
export const getInventoryRecords = (params: InventoryRecordQuery) =>
  get<PageResult<InventoryRecord>>('/wms/inventory/records', { params });
