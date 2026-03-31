-- =============================================
-- 鑫链云ERP系统 - 订单业务库
-- 数据库: xly_erp_order_db
-- 版本: V1.0.6
-- 说明: 创建业务索引（唯一索引、复合索引等）
-- =============================================

-- 设置search_path到dev schema（开发环境）
SET search_path TO dev;

-- ============================================
-- 1. 唯一索引（考虑软删除）
-- 使用部分索引（Partial Index）排除已删除记录
-- ============================================

-- 销售订单号唯一索引（排除已删除）
CREATE UNIQUE INDEX IF NOT EXISTS uk_ord_sales_order_no_active 
    ON dev.ord_sales_order (order_no) 
    WHERE is_deleted = 0;

-- 采购订单号唯一索引（排除已删除）
CREATE UNIQUE INDEX IF NOT EXISTS uk_ord_purchase_order_no_active 
    ON dev.ord_purchase_order (order_no) 
    WHERE is_deleted = 0;

-- 退货单号唯一索引（排除已删除）
CREATE UNIQUE INDEX IF NOT EXISTS uk_ord_return_order_no_active 
    ON dev.ord_return_order (return_no) 
    WHERE is_deleted = 0;

-- 协议编号唯一索引（排除已删除）
CREATE UNIQUE INDEX IF NOT EXISTS uk_ord_price_agreement_no_active 
    ON dev.ord_price_agreement (agreement_no) 
    WHERE is_deleted = 0;

-- ============================================
-- 2. 复合索引（优化常见查询场景）
-- ============================================

-- 销售订单：按客户+订单日期查询
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_customer_date 
    ON dev.ord_sales_order (customer_id, order_date DESC);

-- 销售订单：按状态+日期查询
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_status_date 
    ON dev.ord_sales_order (order_status, order_date DESC);

-- 销售订单：按仓库+状态查询（仓库处理场景）
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_warehouse_status 
    ON dev.ord_sales_order (warehouse_id, order_status);

-- 销售订单：按创建时间查询（数据同步、报表场景）
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_created_at 
    ON dev.ord_sales_order (created_at DESC);

-- 销售订单：按外部订单号查询（API对接场景）
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_external_no 
    ON dev.ord_sales_order (external_order_no) 
    WHERE external_order_no IS NOT NULL;

-- 采购订单：按供应商+订单日期查询
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_supplier_date 
    ON dev.ord_purchase_order (supplier_id, order_date DESC);

-- 采购订单：按状态+日期查询
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_status_date 
    ON dev.ord_purchase_order (order_status, order_date DESC);

-- 采购订单：按仓库+状态查询（入库场景）
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_warehouse_status 
    ON dev.ord_purchase_order (warehouse_id, order_status);

-- 采购订单：按预计到货日期查询
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_arrival_date 
    ON dev.ord_purchase_order (expected_arrival_date) 
    WHERE expected_arrival_date IS NOT NULL;

-- 退换货订单：按客户+申请时间查询
CREATE INDEX IF NOT EXISTS idx_ord_return_order_customer_time 
    ON dev.ord_return_order (customer_id, apply_time DESC);

-- 退换货订单：按仓库+状态查询
CREATE INDEX IF NOT EXISTS idx_ord_return_order_warehouse_status 
    ON dev.ord_return_order (warehouse_id, return_status);

-- 价格协议：按客户+状态+日期查询（快速获取有效协议）
CREATE INDEX IF NOT EXISTS idx_ord_price_agreement_customer_status_date 
    ON dev.ord_price_agreement (customer_id, agreement_status, start_date, end_date);

-- 价格协议明细：按SKU查询（订单定价场景）
CREATE INDEX IF NOT EXISTS idx_ord_price_agreement_item_sku 
    ON dev.ord_price_agreement_item (sku_id) 
    WHERE sku_id IS NOT NULL;

-- ============================================
-- 3. 时间范围索引（报表统计场景）
-- ============================================

-- 销售订单：订单日期范围统计
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_date_range 
    ON dev.ord_sales_order (order_date, order_status, is_deleted);

-- 采购订单：订单日期范围统计
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_date_range 
    ON dev.ord_purchase_order (order_date, order_status, is_deleted);

-- ============================================
-- 4. 外键关联索引（跨服务查询优化）
-- ============================================

-- 销售订单明细：按促销ID查询
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_item_promotion 
    ON dev.ord_sales_order_item (promotion_id) 
    WHERE promotion_id IS NOT NULL;

-- 销售订单：按促销活动ID查询
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_promotion 
    ON dev.ord_sales_order (promotion_id) 
    WHERE promotion_id IS NOT NULL;

-- 销售订单：按优惠券ID查询
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_coupon 
    ON dev.ord_sales_order (coupon_id) 
    WHERE coupon_id IS NOT NULL;

-- ============================================
-- 5. 索引说明注释
-- ============================================

COMMENT ON INDEX dev.uk_ord_sales_order_no_active IS '销售订单号唯一索引（排除已删除记录）';
COMMENT ON INDEX dev.uk_ord_purchase_order_no_active IS '采购订单号唯一索引（排除已删除记录）';
COMMENT ON INDEX dev.uk_ord_return_order_no_active IS '退货单号唯一索引（排除已删除记录）';
COMMENT ON INDEX dev.uk_ord_price_agreement_no_active IS '协议编号唯一索引（排除已删除记录）';
COMMENT ON INDEX dev.idx_ord_sales_order_customer_date IS '销售订单按客户+日期查询索引';
COMMENT ON INDEX dev.idx_ord_sales_order_status_date IS '销售订单按状态+日期查询索引';
COMMENT ON INDEX dev.idx_ord_sales_order_warehouse_status IS '销售订单按仓库+状态查询索引';
COMMENT ON INDEX dev.idx_ord_purchase_order_supplier_date IS '采购订单按供应商+日期查询索引';
COMMENT ON INDEX dev.idx_ord_purchase_order_status_date IS '采购订单按状态+日期查询索引';
COMMENT ON INDEX dev.idx_ord_purchase_order_warehouse_status IS '采购订单按仓库+状态查询索引';
COMMENT ON INDEX dev.idx_ord_return_order_customer_time IS '退换货按客户+申请时间查询索引';
COMMENT ON INDEX dev.idx_ord_price_agreement_customer_status_date IS '价格协议按客户+状态+日期查询索引';
