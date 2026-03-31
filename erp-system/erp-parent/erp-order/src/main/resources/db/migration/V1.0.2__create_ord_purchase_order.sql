-- =============================================
-- 鑫链云ERP系统 - 订单业务库
-- 数据库: xly_erp_order_db
-- 版本: V1.0.2
-- 说明: 创建采购订单主表(ord_purchase_order)和明细表(ord_purchase_order_item)
-- =============================================

-- 设置search_path到dev schema（开发环境）
SET search_path TO dev;

-- ============================================
-- 1. 采购订单主表
-- ============================================
CREATE TABLE IF NOT EXISTS ord_purchase_order (
    id BIGINT NOT NULL DEFAULT next_id(),
    order_no VARCHAR(50) NOT NULL,
    supplier_id BIGINT NOT NULL,
    supplier_name VARCHAR(200) DEFAULT NULL,
    warehouse_id BIGINT NOT NULL,
    warehouse_name VARCHAR(100) DEFAULT NULL,
    buyer_id BIGINT DEFAULT NULL,
    buyer_name VARCHAR(50) DEFAULT NULL,
    order_date DATE NOT NULL,
    expected_arrival_date DATE DEFAULT NULL,
    order_status SMALLINT NOT NULL DEFAULT 1,
    payment_status SMALLINT NOT NULL DEFAULT 1,
    item_count INT NOT NULL DEFAULT 0,
    total_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    order_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    actual_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    paid_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    payable_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    received_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    approval_status SMALLINT NOT NULL DEFAULT 1,
    approval_by BIGINT DEFAULT NULL,
    approval_time TIMESTAMP DEFAULT NULL,
    approval_remark VARCHAR(500) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT DEFAULT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT DEFAULT NULL,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_purchase_order PRIMARY KEY (id)
);

-- 采购订单主表索引
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_supplier_id ON dev.ord_purchase_order (supplier_id);
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_warehouse_id ON dev.ord_purchase_order (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_status ON dev.ord_purchase_order (order_status);
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_date ON dev.ord_purchase_order (order_date);
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_payment_status ON dev.ord_purchase_order (payment_status);
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_buyer_id ON dev.ord_purchase_order (buyer_id);

-- 采购订单主表注释
COMMENT ON TABLE dev.ord_purchase_order IS '采购订单表';
COMMENT ON COLUMN dev.ord_purchase_order.id IS '主键ID';
COMMENT ON COLUMN dev.ord_purchase_order.order_no IS '采购单号';
COMMENT ON COLUMN dev.ord_purchase_order.supplier_id IS '供应商ID（关联mst_supplier）';
COMMENT ON COLUMN dev.ord_purchase_order.supplier_name IS '供应商名称（冗余）';
COMMENT ON COLUMN dev.ord_purchase_order.warehouse_id IS '入库仓库ID（关联mst_warehouse）';
COMMENT ON COLUMN dev.ord_purchase_order.warehouse_name IS '仓库名称（冗余）';
COMMENT ON COLUMN dev.ord_purchase_order.buyer_id IS '采购员ID（关联sys_user）';
COMMENT ON COLUMN dev.ord_purchase_order.buyer_name IS '采购员姓名（冗余）';
COMMENT ON COLUMN dev.ord_purchase_order.order_date IS '订单日期';
COMMENT ON COLUMN dev.ord_purchase_order.expected_arrival_date IS '预计到货日期';
COMMENT ON COLUMN dev.ord_purchase_order.order_status IS '订单状态：1-草稿 2-已提交 3-已确认 4-部分入库 5-已完成 6-已取消';
COMMENT ON COLUMN dev.ord_purchase_order.payment_status IS '支付状态：1-未支付 2-部分支付 3-已支付';
COMMENT ON COLUMN dev.ord_purchase_order.item_count IS '商品种类数';
COMMENT ON COLUMN dev.ord_purchase_order.total_quantity IS '商品总数量';
COMMENT ON COLUMN dev.ord_purchase_order.order_amount IS '订单金额';
COMMENT ON COLUMN dev.ord_purchase_order.tax_amount IS '税额';
COMMENT ON COLUMN dev.ord_purchase_order.actual_amount IS '实际金额';
COMMENT ON COLUMN dev.ord_purchase_order.paid_amount IS '已付金额';
COMMENT ON COLUMN dev.ord_purchase_order.payable_amount IS '应付金额';
COMMENT ON COLUMN dev.ord_purchase_order.received_quantity IS '已入库数量';
COMMENT ON COLUMN dev.ord_purchase_order.approval_status IS '审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝';
COMMENT ON COLUMN dev.ord_purchase_order.approval_by IS '审批人ID';
COMMENT ON COLUMN dev.ord_purchase_order.approval_time IS '审批时间';
COMMENT ON COLUMN dev.ord_purchase_order.approval_remark IS '审批备注';
COMMENT ON COLUMN dev.ord_purchase_order.remark IS '备注';
COMMENT ON COLUMN dev.ord_purchase_order.created_at IS '创建时间';
COMMENT ON COLUMN dev.ord_purchase_order.created_by IS '创建人ID';
COMMENT ON COLUMN dev.ord_purchase_order.updated_at IS '更新时间';
COMMENT ON COLUMN dev.ord_purchase_order.updated_by IS '更新人ID';
COMMENT ON COLUMN dev.ord_purchase_order.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN dev.ord_purchase_order.version IS '乐观锁版本号';

-- ============================================
-- 2. 采购订单明细表
-- ============================================
CREATE TABLE IF NOT EXISTS ord_purchase_order_item (
    id BIGINT NOT NULL DEFAULT next_id(),
    order_id BIGINT NOT NULL,
    order_no VARCHAR(50) DEFAULT NULL,
    item_no INT NOT NULL,
    product_id BIGINT NOT NULL,
    product_code VARCHAR(50) DEFAULT NULL,
    product_name VARCHAR(200) DEFAULT NULL,
    sku_id BIGINT NOT NULL,
    sku_code VARCHAR(50) DEFAULT NULL,
    sku_name VARCHAR(200) DEFAULT NULL,
    spec VARCHAR(200) DEFAULT NULL,
    unit VARCHAR(20) DEFAULT NULL,
    quantity DECIMAL(18,4) NOT NULL,
    unit_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    tax_rate DECIMAL(5,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    received_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT DEFAULT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT DEFAULT NULL,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_purchase_order_item PRIMARY KEY (id)
);

-- 采购订单明细表索引
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_item_order_id ON dev.ord_purchase_order_item (order_id);
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_item_sku_id ON dev.ord_purchase_order_item (sku_id);
CREATE INDEX IF NOT EXISTS idx_ord_purchase_order_item_product_id ON dev.ord_purchase_order_item (product_id);

-- 采购订单明细表注释
COMMENT ON TABLE dev.ord_purchase_order_item IS '采购订单明细表';
COMMENT ON COLUMN dev.ord_purchase_order_item.id IS '主键ID';
COMMENT ON COLUMN dev.ord_purchase_order_item.order_id IS '采购订单ID';
COMMENT ON COLUMN dev.ord_purchase_order_item.order_no IS '采购单号（冗余）';
COMMENT ON COLUMN dev.ord_purchase_order_item.item_no IS '行号';
COMMENT ON COLUMN dev.ord_purchase_order_item.product_id IS '商品ID（关联mst_product）';
COMMENT ON COLUMN dev.ord_purchase_order_item.product_code IS '商品编码（冗余）';
COMMENT ON COLUMN dev.ord_purchase_order_item.product_name IS '商品名称（冗余）';
COMMENT ON COLUMN dev.ord_purchase_order_item.sku_id IS 'SKU ID（关联mst_product_sku）';
COMMENT ON COLUMN dev.ord_purchase_order_item.sku_code IS 'SKU编码（冗余）';
COMMENT ON COLUMN dev.ord_purchase_order_item.sku_name IS 'SKU名称（冗余）';
COMMENT ON COLUMN dev.ord_purchase_order_item.spec IS '规格描述';
COMMENT ON COLUMN dev.ord_purchase_order_item.unit IS '单位';
COMMENT ON COLUMN dev.ord_purchase_order_item.quantity IS '采购数量';
COMMENT ON COLUMN dev.ord_purchase_order_item.unit_price IS '单价';
COMMENT ON COLUMN dev.ord_purchase_order_item.tax_rate IS '税率（%）';
COMMENT ON COLUMN dev.ord_purchase_order_item.tax_amount IS '税额';
COMMENT ON COLUMN dev.ord_purchase_order_item.amount IS '金额';
COMMENT ON COLUMN dev.ord_purchase_order_item.received_quantity IS '已入库数量';
COMMENT ON COLUMN dev.ord_purchase_order_item.remark IS '备注';
COMMENT ON COLUMN dev.ord_purchase_order_item.created_at IS '创建时间';
COMMENT ON COLUMN dev.ord_purchase_order_item.created_by IS '创建人ID';
COMMENT ON COLUMN dev.ord_purchase_order_item.updated_at IS '更新时间';
COMMENT ON COLUMN dev.ord_purchase_order_item.updated_by IS '更新人ID';
COMMENT ON COLUMN dev.ord_purchase_order_item.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN dev.ord_purchase_order_item.version IS '乐观锁版本号';
