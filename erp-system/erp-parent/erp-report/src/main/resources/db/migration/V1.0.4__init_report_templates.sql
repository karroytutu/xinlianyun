-- ============================================
-- 初始化报表模板数据
-- ============================================

-- 销售日报
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800101, 'SALES_DAILY', '销售日报', 'SALES', 'DAILY',
    '{"services":[{"name":"order-svc","endpoint":"/order/internal/v1/sales-orders/statistics"}],"aggregation":"single"}',
    'SCHEDULED', 60, '0 6 * * *', 1);

-- 销售月报
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800102, 'SALES_MONTHLY', '销售月报', 'SALES', 'MONTHLY',
    '{"services":[{"name":"order-svc","endpoint":"/order/internal/v1/sales-orders/statistics"}],"aggregation":"single"}',
    'SCHEDULED', 120, '0 6 1 * *', 1);

-- 库存统计表
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800201, 'INVENTORY_STAT', '库存统计表', 'INVENTORY', 'DAILY',
    '{"services":[{"name":"wms-svc","endpoint":"/wms/internal/v1/inventory/statistics"}],"aggregation":"single"}',
    'SCHEDULED', 30, '0 */30 * * * ?', 1);

-- 库存预警报表（实时）
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, is_active)
VALUES (800202, 'INVENTORY_ALERT', '库存预警报表', 'INVENTORY', 'REALTIME',
    '{"services":[{"name":"wms-svc","endpoint":"/wms/internal/v1/inventory/alerts"}],"aggregation":"single"}',
    'REALTIME', 0, 1);

-- 财务报表-应收账款日报
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800301, 'FINANCE_RECEIVABLE_DAILY', '应收账款日报', 'FINANCE', 'DAILY',
    '{"services":[{"name":"finance-svc","endpoint":"/finance/internal/v1/receivables/statistics"}],"aggregation":"single"}',
    'SCHEDULED', 60, '0 6 * * *', 1);

-- 财务报表-应付账款日报
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800302, 'FINANCE_PAYABLE_DAILY', '应付账款日报', 'FINANCE', 'DAILY',
    '{"services":[{"name":"finance-svc","endpoint":"/finance/internal/v1/payables/statistics"}],"aggregation":"single"}',
    'SCHEDULED', 60, '0 6 * * *', 1);

-- 运营概览Dashboard
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800401, 'OPERATION_DASHBOARD', '运营概览Dashboard', 'OPERATION', 'DAILY',
    '{"services":[{"name":"order-svc","endpoint":"/order/internal/v1/statistics"},{"name":"wms-svc","endpoint":"/wms/internal/v1/statistics"},{"name":"finance-svc","endpoint":"/finance/internal/v1/statistics"}],"aggregation":"merge"}',
    'SCHEDULED', 5, '0 */5 * * * ?', 1);

-- 采购报表
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800501, 'PURCHASE_DAILY', '采购日报', 'PURCHASE', 'DAILY',
    '{"services":[{"name":"order-svc","endpoint":"/order/internal/v1/purchase-orders/statistics"}],"aggregation":"single"}',
    'SCHEDULED', 60, '0 6 * * *', 1);

-- 客户分析报表
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800601, 'CUSTOMER_ANALYSIS', '客户分析报表', 'CUSTOMER', 'WEEKLY',
    '{"services":[{"name":"crm-svc","endpoint":"/crm/internal/v1/customers/statistics"},{"name":"order-svc","endpoint":"/order/internal/v1/sales-orders/by-customer"}],"aggregation":"merge"}',
    'SCHEDULED', 120, '0 6 * * 1', 1);

-- 供应商分析报表
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800701, 'SUPPLIER_ANALYSIS', '供应商分析报表', 'SUPPLIER', 'MONTHLY',
    '{"services":[{"name":"basics-svc","endpoint":"/basics/internal/v1/suppliers/statistics"},{"name":"order-svc","endpoint":"/order/internal/v1/purchase-orders/by-supplier"}],"aggregation":"merge"}',
    'SCHEDULED', 120, '0 6 1 * *', 1);

-- 车辆配送报表
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800801, 'DELIVERY_DAILY', '车辆配送日报', 'DELIVERY', 'DAILY',
    '{"services":[{"name":"wms-svc","endpoint":"/wms/internal/v1/delivery/statistics"}],"aggregation":"single"}',
    'SCHEDULED', 60, '0 6 * * *', 1);
