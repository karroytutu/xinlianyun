import { get } from '@/api/http';
import type {
  SalesReportParams,
  SalesReport,
  InventoryReportParams,
  InventoryReport,
  FinanceReportParams,
  FinanceReport,
  DashboardSummary,
} from '@/types/report';

/** 获取销售报表 */
export const getSalesReport = (params: SalesReportParams) =>
  get<SalesReport>('/report/sales', { params });

/** 获取库存报表 */
export const getInventoryReport = (params: InventoryReportParams) =>
  get<InventoryReport>('/report/inventory', { params });

/** 获取财务报表 */
export const getFinanceReport = (params: FinanceReportParams) =>
  get<FinanceReport>('/report/finance', { params });

/** 获取仪表盘汇总数据 */
export const getDashboardSummary = () =>
  get<DashboardSummary>('/report/dashboard/summary');
