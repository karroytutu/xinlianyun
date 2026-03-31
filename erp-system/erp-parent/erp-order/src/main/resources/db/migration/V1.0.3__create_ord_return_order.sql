-- =============================================
-- 鑫链云ERP系统 - 订单业务库
-- 数据库: xly_erp_order_db
-- 版本: V1.0.3
-- 说明: 创建退换货订单主表(ord_return_order)和明细表(ord_return_order_item)
-- =============================================

-- 设置search_path到dev schema（开发环境）
SET search_path TO dev;

-- ============================================
-- 1. 退换货订单主表
-- ============================================
CREATE TABLE IF NOT EXISTS ord_return_order (
    id BIGINT NOT NULL DEFAULT next_id(),
    return_no VARCHAR(50) NOT NULL,
    return_type SMALLINT NOT NULL,
    original_order_id BIGINT DEFAULT NULL,
    original_order_no VARCHAR(50) DEFAULT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200) DEFAULT NULL,
    warehouse_id BIGINT DEFAULT NULL,
    warehouse_name VARCHAR(100) DEFAULT NULL,
    return_status SMALLINT NOT NULL DEFAULT 1,
    return_reason VARCHAR(500) DEFAULT NULL,
    return_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    refund_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    refund_status SMALLINT NOT NULL DEFAULT 1,
    apply_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approval_by BIGINT DEFAULT NULL,
    approval_time TIMESTAMP DEFAULT NULL,
    approval_remark VARCHAR(500) DEFAULT NULL,
    receive_time TIMESTAMP DEFAULT NULL,
    complete_time TIMESTAMP DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT DEFAULT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT DEFAULT NULL,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_return_order PRIMARY KEY (id)
);

-- 退换货订单主表索引
CREATE INDEX IF NOT EXISTS idx_ord_return_order_customer_id ON dev.ord_return_order (customer_id);
CREATE INDEX IF NOT EXISTS idx_ord_return_order_original_order_id ON dev.ord_return_order (original_order_id);
CREATE INDEX IF NOT EXISTS idx_ord_return_order_status ON dev.ord_return_order (return_status);
CREATE INDEX IF NOT EXISTS idx_ord_return_order_type ON dev.ord_return_order (return_type);
CREATE INDEX IF NOT EXISTS idx_ord_return_order_warehouse_id ON dev.ord_return_order (warehouse_id);

-- 退换货订单主表注释
COMMENT ON TABLE dev.ord_return_order IS '退换货订单表';
COMMENT ON COLUMN dev.ord_return_order.id IS '主键ID';
COMMENT ON COLUMN dev.ord_return_order.return_no IS '退货单号';
COMMENT ON COLUMN dev.ord_return_order.return_type IS '退货类型：1-退货 2-换货';
COMMENT ON COLUMN dev.ord_return_order.original_order_id IS '原订单ID';
COMMENT ON COLUMN dev.ord_return_order.original_order_no IS '原订单号';
COMMENT ON COLUMN dev.ord_return_order.customer_id IS '客户ID';
COMMENT ON COLUMN dev.ord_return_order.customer_name IS '客户名称（冗余）';
COMMENT ON COLUMN dev.ord_return_order.warehouse_id IS '入库仓库ID';
COMMENT ON COLUMN dev.ord_return_order.warehouse_name IS '仓库名称（冗余）';
COMMENT ON COLUMN dev.ord_return_order.return_status IS '退货状态：1-待审核 2-审核通过 3-审核拒绝 4-待收货 5-已入库 6-已完成 7-已取消';
COMMENT ON COLUMN dev.ord_return_order.return_reason IS '退货原因';
COMMENT ON COLUMN dev.ord_return_order.return_amount IS '退货金额';
COMMENT ON COLUMN dev.ord_return_order.refund_amount IS '退款金额';
COMMENT ON COLUMN dev.ord_return_order.refund_status IS '退款状态：1-未退款 2-已退款';
COMMENT ON COLUMN dev.ord_return_order.apply_time IS '申请时间';
COMMENT ON COLUMN dev.ord_return_order.approval_by IS '审批人ID';
COMMENT ON COLUMN dev.ord_return_order.approval_time IS '审批时间';
COMMENT ON COLUMN dev.ord_return_order.approval_remark IS '审批备注';
COMMENT ON COLUMN dev.ord_return_order.receive_time IS '收货时间';
COMMENT ON COLUMN dev.ord_return_order.complete_time IS '完成时间';
COMMENT ON COLUMN dev.ord_return_order.remark IS '备注';
COMMENT ON COLUMN dev.ord_return_order.created_at IS '创建时间';
COMMENT ON COLUMN dev.ord_return_order.created_by IS '创建人ID';
COMMENT ON COLUMN dev.ord_return_order.updated_at IS '更新时间';
COMMENT ON COLUMN dev.ord_return_order.updated_by IS '更新人ID';
COMMENT ON COLUMN dev.ord_return_order.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN dev.ord_return_order.version IS '乐观锁版本号';

-- ============================================
-- 2. 退换货订单明细表
-- ============================================
CREATE TABLE IF NOT EXISTS ord_return_order_item (
    id BIGINT NOT NULL DEFAULT next_id(),
    return_id BIGINT NOT NULL,
    return_no VARCHAR(50) DEFAULT NULL,
    item_no INT NOT NULL,
    original_order_item_id BIGINT DEFAULT NULL,
    product_id BIGINT NOT NULL,
    product_code VARCHAR(50) DEFAULT NULL,
    product_name VARCHAR(200) DEFAULT NULL,
    sku_id BIGINT NOT NULL,
    sku_code VARCHAR(50) DEFAULT NULL,
    sku_name VARCHAR(200) DEFAULT NULL,
    spec VARCHAR(200) DEFAULT NULL,
    unit VARCHAR(20) DEFAULT NULL,
    barcode VARCHAR(50) DEFAULT NULL,
    return_quantity DECIMAL(18,4) NOT NULL,
    unit_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    return_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    received_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    return_reason VARCHAR(500) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT DEFAULT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT DEFAULT NULL,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_return_order_item PRIMARY KEY (id)
);

-- 退换货订单明细表索引
CREATE INDEX IF NOT EXISTS idx_ord_return_order_item_return_id ON dev.ord_return_order_item (return_id);
CREATE INDEX IF NOT EXISTS idx_ord_return_order_item_sku_id ON dev.ord_return_order_item (sku_id);
CREATE INDEX IF NOT EXISTS idx_ord_return_order_item_product_id ON dev.ord_return_order_item (product_id);
CREATE INDEX IF NOT EXISTS idx_ord_return_order_item_original_order_item_id ON dev.ord_return_order_item (original_order_item_id);

-- 退换货订单明细表注释
COMMENT ON TABLE dev.ord_return_order_item IS '退换货订单明细表';
COMMENT ON COLUMN dev.ord_return_order_item.id IS '主键ID';
COMMENT ON COLUMN dev.ord_return_order_item.return_id IS '退货单ID';
COMMENT ON COLUMN dev.ord_return_order_item.return_no IS '退货单号（冗余）';
COMMENT ON COLUMN dev.ord_return_order_item.item_no IS '行号';
COMMENT ON COLUMN dev.ord_return_order_item.original_order_item_id IS '原订单明细ID';
COMMENT ON COLUMN dev.ord_return_order_item.product_id IS '商品ID（关联mst_product）';
COMMENT ON COLUMN dev.ord_return_order_item.product_code IS '商品编码（冗余）';
COMMENT ON COLUMN dev.ord_return_order_item.product_name IS '商品名称（冗余）';
COMMENT ON COLUMN dev.ord_return_order_item.sku_id IS 'SKU ID（关联mst_product_sku）';
COMMENT ON COLUMN dev.ord_return_order_item.sku_code IS 'SKU编码（冗余）';
COMMENT ON COLUMN dev.ord_return_order_item.sku_name IS 'SKU名称（冗余）';
COMMENT ON COLUMN dev.ord_return_order_item.spec IS '规格描述';
COMMENT ON COLUMN dev.ord_return_order_item.unit IS '单位';
COMMENT ON COLUMN dev.ord_return_order_item.barcode IS '条形码';
COMMENT ON COLUMN dev.ord_return_order_item.return_quantity IS '退货数量';
COMMENT ON COLUMN dev.ord_return_order_item.unit_price IS '单价';
COMMENT ON COLUMN dev.ord_return_order_item.return_amount IS '退货金额';
COMMENT ON COLUMN dev.ord_return_order_item.received_quantity IS '已收货数量';
COMMENT ON COLUMN dev.ord_return_order_item.return_reason IS '退货原因';
COMMENT ON COLUMN dev.ord_return_order_item.remark IS '备注';
COMMENT ON COLUMN dev.ord_return_order_item.created_at IS '创建时间';
COMMENT ON COLUMN dev.ord_return_order_item.created_by IS '创建人ID';
COMMENT ON COLUMN dev.ord_return_order_item.updated_at IS '更新时间';
COMMENT ON COLUMN dev.ord_return_order_item.updated_by IS '更新人ID';
COMMENT ON COLUMN dev.ord_return_order_item.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN dev.ord_return_order_item.version IS '乐观锁版本号';
