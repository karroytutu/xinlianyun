/**
 * 报表类型定义
 * 包含销售报表、库存报表、财务报表、运营Dashboard及报表导出等类型
 */

import type { PageParams } from './api';

// ==================== 枚举定义 ====================

/**
 * 报表类型枚举
 */
export enum ReportTypeEnum {
  /** 销售报表 */
  SALES = 'SALES',
  /** 库存报表 */
  INVENTORY = 'INVENTORY',
  /** 财务报表 */
  FINANCE = 'FINANCE',
  /** 运营报表 */
  OPERATION = 'OPERATION',
  /** 采购报表 */
  PURCHASE = 'PURCHASE',
  /** 客户分析 */
  CUSTOMER = 'CUSTOMER',
  /** 供应商分析 */
  SUPPLIER = 'SUPPLIER',
  /** 配送报表 */
  DELIVERY = 'DELIVERY',
}

/**
 * 报表分类枚举
 */
export enum ReportCategoryEnum {
  /** 日报 */
  DAILY = 'DAILY',
  /** 周报 */
  WEEKLY = 'WEEKLY',
  /** 月报 */
  MONTHLY = 'MONTHLY',
  /** 实时 */
  REALTIME = 'REALTIME',
}

/**
 * 报表查询粒度枚举
 */
export enum ReportGranularityEnum {
  /** 按天 */
  DAY = 'day',
  /** 按周 */
  WEEK = 'week',
  /** 按月 */
  MONTH = 'month',
}

// ==================== 通用类型 ====================

/**
 * 时间范围
 */
export interface DatePeriod {
  /** 开始日期 */
  startDate: string;
  /** 结束日期 */
  endDate: string;
}

/**
 * 趋势数据点
 */
export interface TrendDataPoint {
  /** 日期 */
  date: string;
  /** 金额 */
  amount?: number;
  /** 数量 */
  count?: number;
}

// ==================== 销售报表 ====================

/**
 * 销售报表查询参数（日报）
 */
export interface SalesDailyReportQuery {
  /** 查询日期，默认当天 */
  date?: string;
  /** 销售员ID */
  salespersonId?: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 客户ID */
  customerId?: string;
}

/**
 * 销售报表查询参数（月报）
 */
export interface SalesMonthlyReportQuery {
  /** 年份，默认当前年 */
  year?: number;
  /** 月份，默认当前月 */
  month?: number;
  /** 销售员ID */
  salespersonId?: string;
  /** 仓库ID */
  warehouseId?: string;
}

/**
 * 销售报表查询参数（趋势/排行）
 */
export interface SalesReportQuery {
  /** 开始日期 */
  startDate: string;
  /** 结束日期 */
  endDate: string;
  /** 销售员ID */
  salespersonId?: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 客户ID */
  customerId?: string;
  /** 商品分类ID */
  categoryId?: string;
  /** 查询粒度：day/week/month */
  granularity?: ReportGranularityEnum;
  /** 返回条数（排行用） */
  limit?: number;
  /** 排序字段（排行用） */
  sortField?: string;
  /** 排序方向：asc/desc */
  sortOrder?: string;
}

/**
 * 销售日报汇总数据
 */
export interface SalesSummary {
  /** 订单数量 */
  orderCount: number;
  /** 销售总额 */
  totalAmount: number;
  /** 销售总数量 */
  totalQuantity: number;
  /** 客户数量 */
  customerCount: number;
  /** 平均订单金额 */
  avgOrderAmount: number;
  /** 环比增长率（月报用） */
  growthRate?: number;
  /** 总销售额 */
  totalSales?: number;
  /** 总订单数 */
  totalOrders?: number;
  /** 退货金额 */
  totalReturnAmount?: number;
  /** 净销售额 */
  netSales?: number;
}

/**
 * 销售报表明细行
 */
export interface SalesReportItem {
  /** 排名 */
  rank?: number;
  /** 客户ID */
  customerId?: string;
  /** 客户名称 */
  customerName?: string;
  /** 商品ID */
  productId?: string;
  /** 商品编码 */
  productCode?: string;
  /** 商品名称 */
  productName?: string;
  /** 分类名称 */
  categoryName?: string;
  /** 销售员ID */
  salespersonId?: string;
  /** 销售员姓名 */
  salespersonName?: string;
  /** 组织名称 */
  organizationName?: string;
  /** 订单数量 */
  orderCount: number;
  /** 销售数量 */
  totalQuantity?: number;
  /** 销售金额 */
  totalAmount: number;
  /** 平均订单金额 */
  avgOrderAmount?: number;
  /** 平均价格 */
  avgPrice?: number;
  /** 增长率 */
  growthRate?: number;
  /** 新客户数量 */
  newCustomerCount?: number;
  /** 完成率 */
  completionRate?: number;
  /** 退货金额 */
  returnAmount?: number;
}

/**
 * 销售日报数据
 */
export interface SalesDailyReportData {
  /** 报表日期 */
  reportDate: string;
  /** 汇总数据 */
  summary: SalesSummary;
  /** 按小时分布 */
  byHour?: Array<{
    hour: number;
    orderCount: number;
    amount: number;
  }>;
  /** 按客户分布 */
  byCustomer?: SalesReportItem[];
  /** 热销商品 */
  topProducts?: SalesReportItem[];
  /** 生成时间 */
  generatedAt?: string;
}

/**
 * 销售月报数据
 */
export interface SalesMonthlyReportData {
  /** 报表月份（格式：YYYY-MM） */
  reportMonth: string;
  /** 汇总数据 */
  summary: SalesSummary;
  /** 按周分布 */
  byWeek?: Array<{
    week: number;
    orderCount: number;
    amount: number;
  }>;
  /** 按销售员分布 */
  bySalesperson?: SalesReportItem[];
  /** 头部客户 */
  topCustomers?: SalesReportItem[];
  /** 热销商品 */
  topProducts?: SalesReportItem[];
}

/**
 * 销售趋势数据
 */
export interface SalesTrendData {
  /** 查询时间段 */
  period: DatePeriod;
  /** 查询粒度 */
  granularity: string;
  /** 趋势数据 */
  trend: Array<{
    date: string;
    orderCount: number;
    amount: number;
    quantity: number;
  }>;
  /** 同比对比 */
  comparison?: {
    currentPeriod: { totalAmount: number; orderCount: number };
    previousPeriod: { totalAmount: number; orderCount: number };
    growthRate: number;
  };
}

// ==================== 库存报表 ====================

/**
 * 库存报表查询参数
 */
export interface InventoryReportQuery {
  /** 仓库ID */
  warehouseId?: string;
  /** 商品分类ID */
  categoryId?: string;
  /** 商品编码（模糊查询） */
  productCode?: string;
  /** 预警类型：low/overdue/all */
  alertType?: string;
  /** 开始日期（周转分析用） */
  startDate?: string;
  /** 结束日期（周转分析用） */
  endDate?: string;
  /** 页码 */
  page?: number;
  /** 每页条数 */
  size?: number;
}

/**
 * 库存汇总数据
 */
export interface InventorySummary {
  /** SKU总数 */
  totalSkus: number;
  /** 库存总数量 */
  totalQuantity: number;
  /** 库存总金额 */
  totalAmount: number;
  /** 预警数量 */
  alertCount: number;
}

/**
 * 库存报表明细行
 */
export interface InventoryReportItem {
  /** SKU ID */
  skuId: string;
  /** SKU编码 */
  skuCode?: string;
  /** 商品名称 */
  productName?: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 仓库名称 */
  warehouseName?: string;
  /** 分类名称 */
  categoryName?: string;
  /** 当前库存数量 */
  currentQuantity?: number;
  /** 安全库存 */
  safetyStock?: number;
  /** 预警类型（low/overdue） */
  alertType?: string;
  /** 预警级别（warning/critical） */
  alertLevel?: string;
  /** 缺货数量 */
  shortageQuantity?: number;
  /** 建议采购数量 */
  suggestedPurchaseQty?: number;
  /** 日均销量 */
  dailySalesAvg?: number;
  /** 平均库存 */
  avgInventory?: number;
  /** 销售数量 */
  salesQuantity?: number;
  /** 周转率 */
  turnoverRate?: number;
  /** 周转天数 */
  turnoverDays?: number;
  /** 库存状态 */
  status?: string;
}

/**
 * 库存统计报表数据
 */
export interface InventoryStatisticsData {
  /** 汇总数据 */
  summary: InventorySummary;
  /** 按仓库分布 */
  byWarehouse?: Array<{
    warehouseId: string;
    warehouseName: string;
    skuCount: number;
    totalQuantity: number;
    totalAmount: number;
    alertCount: number;
  }>;
  /** 按分类分布 */
  byCategory?: Array<{
    categoryId: string;
    categoryName: string;
    skuCount: number;
    totalQuantity: number;
    totalAmount: number;
  }>;
  /** 生成时间 */
  generatedAt?: string;
}

// ==================== 财务报表 ====================

/**
 * 财务报表查询参数
 */
export interface FinanceReportQuery {
  /** 开始日期 */
  startDate: string;
  /** 结束日期 */
  endDate: string;
  /** 收支类型：income/expense/all */
  type?: string;
  /** 客户ID（应收账龄用） */
  customerId?: string;
  /** 供应商ID（应付账龄用） */
  supplierId?: string;
  /** 截止日期（账龄分析用） */
  asOfDate?: string;
}

/**
 * 财务收支汇总数据
 */
export interface FinanceSummary {
  /** 总收入 */
  totalIncome: number;
  /** 总支出 */
  totalExpense: number;
  /** 净收入 */
  netIncome: number;
  /** 利润率（%） */
  profitMargin: number;
}

/**
 * 财务报表数据
 */
export interface FinanceReportData {
  /** 查询时间段 */
  period: DatePeriod;
  /** 收支汇总 */
  summary: FinanceSummary;
  /** 收入分类明细 */
  byType?: Array<{
    type: string;
    typeName: string;
    amount: number;
    percentage: number;
  }>;
  /** 支出明细 */
  expenseBreakdown?: Array<{
    type: string;
    typeName: string;
    amount: number;
    percentage: number;
  }>;
  /** 收支趋势 */
  trend?: Array<{
    date: string;
    income: number;
    expense: number;
    net: number;
  }>;
}

/**
 * 账龄分析数据
 */
export interface AgingAnalysisData {
  /** 截止日期 */
  asOfDate: string;
  /** 汇总 */
  summary: {
    totalReceivable?: number;
    totalPayable?: number;
    customerCount?: number;
    supplierCount?: number;
    overdueAmount: number;
    overdueRate: number;
  };
  /** 账龄分布 */
  agingDistribution: Array<{
    range: string;
    amount: number;
    percentage: number;
    customerCount?: number;
    supplierCount?: number;
  }>;
  /** 逾期明细 */
  topOverdue?: Array<{
    customerId?: string;
    customerName?: string;
    supplierId?: string;
    supplierName?: string;
    totalReceivable?: number;
    totalPayable?: number;
    overdueAmount: number;
    overdueDays: number;
    lastPaymentDate?: string;
  }>;
}

// ==================== Dashboard ====================

/**
 * 销售指标
 */
export interface SalesMetrics {
  /** 今日销售额 */
  todayAmount: number;
  /** 今日订单数 */
  todayOrders: number;
  /** 本月销售额 */
  monthAmount: number;
  /** 本月增长率（%） */
  monthGrowth?: number;
  /** 目标完成率（%） */
  targetCompletion?: number;
}

/**
 * 库存指标
 */
export interface InventoryMetrics {
  /** SKU总数 */
  totalSkus: number;
  /** 库存总金额 */
  totalAmount: number;
  /** 预警数量 */
  alertCount: number;
  /** 周转率 */
  turnoverRate?: number;
}

/**
 * 财务指标
 */
export interface FinanceMetrics {
  /** 应收账款 */
  receivable: number;
  /** 应付账款 */
  payable: number;
  /** 今日收款 */
  todayCollection: number;
  /** 今日付款 */
  todayPayment: number;
}

/**
 * 配送指标
 */
export interface DeliveryMetrics {
  /** 待配送订单数 */
  pendingOrders: number;
  /** 配送中订单数 */
  inTransitOrders: number;
  /** 今日已送达 */
  todayDelivered: number;
  /** 平均配送时长（小时） */
  avgDeliveryTime?: number;
}

/**
 * 仪表板汇总数据
 */
export interface DashboardSummary {
  /** 报表日期 */
  reportDate: string;
  /** 销售指标 */
  sales: SalesMetrics;
  /** 库存指标 */
  inventory: InventoryMetrics;
  /** 财务指标 */
  finance: FinanceMetrics;
  /** 配送指标 */
  delivery: DeliveryMetrics;
  /** 近7天趋势 */
  trends?: {
    salesTrend: TrendDataPoint[];
    orderTrend: TrendDataPoint[];
  };
  /** 生成时间 */
  generatedAt?: string;
}

// ==================== 报表模板 ====================

/**
 * 报表模板实体
 */
export interface ReportTemplate {
  /** 模板ID */
  id: string;
  /** 模板编码 */
  templateCode: string;
  /** 模板名称 */
  templateName: string;
  /** 报表类型 */
  reportType: ReportTypeEnum;
  /** 报表分类 */
  reportCategory?: ReportCategoryEnum;
  /** 描述 */
  description?: string;
  /** 数据源配置（JSON格式） */
  dataSource?: string;
  /** 缓存策略（SCHEDULED/MANUAL/REALTIME） */
  cacheStrategy?: string;
  /** 缓存过期时间（分钟） */
  cacheExpireMinutes?: number;
  /** 定时调度表达式 */
  scheduleCron?: string;
  /** 是否启用：1-启用 0-禁用 */
  isActive: number;
  /** 备注 */
  remark?: string;
  /** 创建时间 */
  createdAt?: string;
  /** 更新时间 */
  updatedAt?: string;
}

/**
 * 报表模板查询参数
 */
export interface ReportTemplateQuery {
  /** 页码 */
  page?: number;
  /** 每页条数 */
  size?: number;
  /** 模板编码 */
  templateCode?: string;
  /** 模板名称（模糊查询） */
  templateName?: string;
  /** 报表类型 */
  reportType?: ReportTypeEnum;
  /** 是否启用 */
  isActive?: number;
}

// ==================== 报表查询参数 ====================

/** 销售报表查询参数 */
export interface SalesReportParams {
  /** 页码 */
  page?: number;
  /** 每页条数 */
  size?: number;
  /** 开始日期 */
  startDate: string;
  /** 结束日期 */
  endDate: string;
  /** 销售员ID */
  salespersonId?: string;
  /** 仓库ID */
  warehouseId?: string;
  /** 客户ID */
  customerId?: string;
  /** 查询粒度 */
  granularity?: ReportGranularityEnum;
}

/** 销售报表数据 */
export interface SalesReport {
  /** 查询时间段 */
  period: DatePeriod;
  /** 汇总数据 */
  summary: SalesSummary;
  /** 明细数据 */
  items: SalesReportItem[];
  /** 详情数据（兼容旧代码） */
  details?: SalesReportItem[];
  /** 趋势数据 */
  trend?: TrendDataPoint[];
}

/** 库存报表查询参数 */
export interface InventoryReportParams {
  /** 仓库ID */
  warehouseId?: string;
  /** 商品分类ID */
  categoryId?: string;
  /** 预警类型 */
  alertType?: string;
  /** 开始日期 */
  startDate?: string;
  /** 结束日期 */
  endDate?: string;
  /** 页码 */
  page?: number;
  /** 每页条数 */
  size?: number;
}

/** 库存报表数据 */
export interface InventoryReport {
  /** 汇总数据 */
  summary: InventorySummary;
  /** 明细数据 */
  items: InventoryReportItem[];
  /** 按仓库分布 */
  byWarehouse?: Array<{
    warehouseId: string;
    warehouseName: string;
    skuCount: number;
    totalQuantity: number;
    totalAmount: number;
  }>;
}

/** 财务报表查询参数 */
export interface FinanceReportParams {
  /** 开始日期 */
  startDate: string;
  /** 结束日期 */
  endDate: string;
  /** 收支类型 */
  type?: string;
}

/** 财务报表数据 */
export interface FinanceReport {
  /** 查询时间段 */
  period: DatePeriod;
  /** 收支汇总 */
  summary: FinanceSummary;
  /** 收入明细 */
  incomeItems?: Array<{
    type: string;
    typeName: string;
    amount: number;
    percentage: number;
  }>;
  /** 支出明细 */
  expenseItems?: Array<{
    type: string;
    typeName: string;
    amount: number;
    percentage: number;
  }>;
  /** 趋势数据 */
  trend?: TrendDataPoint[];
}

// ==================== 报表导出 ====================

/**
 * 报表导出参数
 */
export interface ReportExportParams {
  /** 报表类型 */
  reportType: ReportTypeEnum;
  /** 报表分类（日报/月报等） */
  reportCategory?: string;
  /** 查询参数（各报表通用） */
  queryParams?: Record<string, any>;
  /** 导出格式：xlsx/csv/pdf */
  exportFormat?: 'xlsx' | 'csv' | 'pdf';
  /** 导出文件名 */
  fileName?: string;
  /** 报表标题 */
  title?: string;
}
