-- =============================================
-- 鑫链云ERP系统 - 订单业务库
-- 数据库: xly_erp_order_db
-- 版本: V1.0.1
-- 说明: 创建销售订单主表(ord_sales_order)和明细表(ord_sales_order_item)
-- =============================================

-- 设置search_path到dev schema（开发环境）
SET search_path TO dev;

-- ============================================
-- 1. 销售订单主表
-- ============================================
CREATE TABLE IF NOT EXISTS ord_sales_order (
    id BIGINT NOT NULL DEFAULT next_id(),
    order_no VARCHAR(50) NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200) DEFAULT NULL,
    salesperson_id BIGINT DEFAULT NULL,
    salesperson_name VARCHAR(50) DEFAULT NULL,
    warehouse_id BIGINT DEFAULT NULL,
    warehouse_name VARCHAR(100) DEFAULT NULL,
    order_date DATE NOT NULL,
    order_status SMALLINT NOT NULL DEFAULT 1,
    payment_status SMALLINT NOT NULL DEFAULT 1,
    delivery_status SMALLINT NOT NULL DEFAULT 1,
    item_count INT NOT NULL DEFAULT 0,
    total_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    order_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    actual_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    paid_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    receivable_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    delivery_fee DECIMAL(18,4) NOT NULL DEFAULT 0,
    receiver_name VARCHAR(50) DEFAULT NULL,
    receiver_phone VARCHAR(20) DEFAULT NULL,
    receiver_address VARCHAR(500) DEFAULT NULL,
    province VARCHAR(50) DEFAULT NULL,
    city VARCHAR(50) DEFAULT NULL,
    district VARCHAR(50) DEFAULT NULL,
    expected_delivery_date DATE DEFAULT NULL,
    actual_delivery_time TIMESTAMP DEFAULT NULL,
    approval_status SMALLINT NOT NULL DEFAULT 1,
    approval_by BIGINT DEFAULT NULL,
    approval_time TIMESTAMP DEFAULT NULL,
    approval_remark VARCHAR(500) DEFAULT NULL,
    source SMALLINT NOT NULL DEFAULT 1,
    external_order_no VARCHAR(100) DEFAULT NULL,
    promotion_id BIGINT DEFAULT NULL,
    coupon_id BIGINT DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT DEFAULT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT DEFAULT NULL,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_sales_order PRIMARY KEY (id)
);

-- 销售订单主表索引
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_customer_id ON dev.ord_sales_order (customer_id);
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_salesperson_id ON dev.ord_sales_order (salesperson_id);
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_warehouse_id ON dev.ord_sales_order (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_status ON dev.ord_sales_order (order_status);
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_date ON dev.ord_sales_order (order_date);
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_payment_status ON dev.ord_sales_order (payment_status);
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_delivery_status ON dev.ord_sales_order (delivery_status);

-- 销售订单主表注释
COMMENT ON TABLE dev.ord_sales_order IS '销售订单表';
COMMENT ON COLUMN dev.ord_sales_order.id IS '主键ID';
COMMENT ON COLUMN dev.ord_sales_order.order_no IS '订单号';
COMMENT ON COLUMN dev.ord_sales_order.customer_id IS '客户ID（关联crm_customer）';
COMMENT ON COLUMN dev.ord_sales_order.customer_name IS '客户名称（冗余）';
COMMENT ON COLUMN dev.ord_sales_order.salesperson_id IS '销售员ID（关联sys_user）';
COMMENT ON COLUMN dev.ord_sales_order.salesperson_name IS '销售员姓名（冗余）';
COMMENT ON COLUMN dev.ord_sales_order.warehouse_id IS '仓库ID（关联mst_warehouse）';
COMMENT ON COLUMN dev.ord_sales_order.warehouse_name IS '仓库名称（冗余）';
COMMENT ON COLUMN dev.ord_sales_order.order_date IS '订单日期';
COMMENT ON COLUMN dev.ord_sales_order.order_status IS '订单状态：1-草稿 2-已提交 3-已确认 4-仓库处理中 5-已发货 6-已送达 7-已完成 8-已取消';
COMMENT ON COLUMN dev.ord_sales_order.payment_status IS '支付状态：1-未支付 2-部分支付 3-已支付';
COMMENT ON COLUMN dev.ord_sales_order.delivery_status IS '配送状态：1-待配送 2-配送中 3-已送达';
COMMENT ON COLUMN dev.ord_sales_order.item_count IS '商品种类数';
COMMENT ON COLUMN dev.ord_sales_order.total_quantity IS '商品总数量';
COMMENT ON COLUMN dev.ord_sales_order.order_amount IS '订单金额';
COMMENT ON COLUMN dev.ord_sales_order.discount_amount IS '优惠金额';
COMMENT ON COLUMN dev.ord_sales_order.actual_amount IS '实际金额';
COMMENT ON COLUMN dev.ord_sales_order.paid_amount IS '已付金额';
COMMENT ON COLUMN dev.ord_sales_order.receivable_amount IS '应收金额';
COMMENT ON COLUMN dev.ord_sales_order.delivery_fee IS '运费';
COMMENT ON COLUMN dev.ord_sales_order.receiver_name IS '收货人姓名';
COMMENT ON COLUMN dev.ord_sales_order.receiver_phone IS '收货人电话';
COMMENT ON COLUMN dev.ord_sales_order.receiver_address IS '收货地址';
COMMENT ON COLUMN dev.ord_sales_order.province IS '省份';
COMMENT ON COLUMN dev.ord_sales_order.city IS '城市';
COMMENT ON COLUMN dev.ord_sales_order.district IS '区县';
COMMENT ON COLUMN dev.ord_sales_order.expected_delivery_date IS '预计送达日期';
COMMENT ON COLUMN dev.ord_sales_order.actual_delivery_time IS '实际送达时间';
COMMENT ON COLUMN dev.ord_sales_order.approval_status IS '审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝';
COMMENT ON COLUMN dev.ord_sales_order.approval_by IS '审批人ID';
COMMENT ON COLUMN dev.ord_sales_order.approval_time IS '审批时间';
COMMENT ON COLUMN dev.ord_sales_order.approval_remark IS '审批备注';
COMMENT ON COLUMN dev.ord_sales_order.source IS '订单来源：1-PC端 2-移动端 3-小程序 4-API';
COMMENT ON COLUMN dev.ord_sales_order.external_order_no IS '外部订单号';
COMMENT ON COLUMN dev.ord_sales_order.promotion_id IS '关联促销活动ID';
COMMENT ON COLUMN dev.ord_sales_order.coupon_id IS '关联优惠券ID';
COMMENT ON COLUMN dev.ord_sales_order.remark IS '备注';
COMMENT ON COLUMN dev.ord_sales_order.created_at IS '创建时间';
COMMENT ON COLUMN dev.ord_sales_order.created_by IS '创建人ID';
COMMENT ON COLUMN dev.ord_sales_order.updated_at IS '更新时间';
COMMENT ON COLUMN dev.ord_sales_order.updated_by IS '更新人ID';
COMMENT ON COLUMN dev.ord_sales_order.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN dev.ord_sales_order.version IS '乐观锁版本号';

-- ============================================
-- 2. 销售订单明细表
-- ============================================
CREATE TABLE IF NOT EXISTS ord_sales_order_item (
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
    barcode VARCHAR(50) DEFAULT NULL,
    quantity DECIMAL(18,4) NOT NULL,
    unit_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    cost_price DECIMAL(18,4) DEFAULT NULL,
    min_price DECIMAL(18,4) DEFAULT NULL,
    discount_rate DECIMAL(5,2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    tax_rate DECIMAL(5,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    delivered_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    returned_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    is_gift SMALLINT NOT NULL DEFAULT 0,
    promotion_id BIGINT DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT DEFAULT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT DEFAULT NULL,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_sales_order_item PRIMARY KEY (id)
);

-- 销售订单明细表索引
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_item_order_id ON dev.ord_sales_order_item (order_id);
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_item_sku_id ON dev.ord_sales_order_item (sku_id);
CREATE INDEX IF NOT EXISTS idx_ord_sales_order_item_product_id ON dev.ord_sales_order_item (product_id);

-- 销售订单明细表注释
COMMENT ON TABLE dev.ord_sales_order_item IS '销售订单明细表';
COMMENT ON COLUMN dev.ord_sales_order_item.id IS '主键ID';
COMMENT ON COLUMN dev.ord_sales_order_item.order_id IS '订单ID';
COMMENT ON COLUMN dev.ord_sales_order_item.order_no IS '订单号（冗余）';
COMMENT ON COLUMN dev.ord_sales_order_item.item_no IS '行号';
COMMENT ON COLUMN dev.ord_sales_order_item.product_id IS '商品ID（关联mst_product）';
COMMENT ON COLUMN dev.ord_sales_order_item.product_code IS '商品编码（冗余）';
COMMENT ON COLUMN dev.ord_sales_order_item.product_name IS '商品名称（冗余）';
COMMENT ON COLUMN dev.ord_sales_order_item.sku_id IS 'SKU ID（关联mst_product_sku）';
COMMENT ON COLUMN dev.ord_sales_order_item.sku_code IS 'SKU编码（冗余）';
COMMENT ON COLUMN dev.ord_sales_order_item.sku_name IS 'SKU名称（冗余）';
COMMENT ON COLUMN dev.ord_sales_order_item.spec IS '规格描述';
COMMENT ON COLUMN dev.ord_sales_order_item.unit IS '单位';
COMMENT ON COLUMN dev.ord_sales_order_item.barcode IS '条形码';
COMMENT ON COLUMN dev.ord_sales_order_item.quantity IS '数量';
COMMENT ON COLUMN dev.ord_sales_order_item.unit_price IS '单价';
COMMENT ON COLUMN dev.ord_sales_order_item.cost_price IS '成本价';
COMMENT ON COLUMN dev.ord_sales_order_item.min_price IS '最低价';
COMMENT ON COLUMN dev.ord_sales_order_item.discount_rate IS '折扣率（%）';
COMMENT ON COLUMN dev.ord_sales_order_item.discount_amount IS '折扣金额';
COMMENT ON COLUMN dev.ord_sales_order_item.amount IS '金额';
COMMENT ON COLUMN dev.ord_sales_order_item.tax_rate IS '税率（%）';
COMMENT ON COLUMN dev.ord_sales_order_item.tax_amount IS '税额';
COMMENT ON COLUMN dev.ord_sales_order_item.delivered_quantity IS '已发货数量';
COMMENT ON COLUMN dev.ord_sales_order_item.returned_quantity IS '已退货数量';
COMMENT ON COLUMN dev.ord_sales_order_item.is_gift IS '是否赠品：1-是 0-否';
COMMENT ON COLUMN dev.ord_sales_order_item.promotion_id IS '关联促销ID';
COMMENT ON COLUMN dev.ord_sales_order_item.remark IS '备注';
COMMENT ON COLUMN dev.ord_sales_order_item.created_at IS '创建时间';
COMMENT ON COLUMN dev.ord_sales_order_item.created_by IS '创建人ID';
COMMENT ON COLUMN dev.ord_sales_order_item.updated_at IS '更新时间';
COMMENT ON COLUMN dev.ord_sales_order_item.updated_by IS '更新人ID';
COMMENT ON COLUMN dev.ord_sales_order_item.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN dev.ord_sales_order_item.version IS '乐观锁版本号';
