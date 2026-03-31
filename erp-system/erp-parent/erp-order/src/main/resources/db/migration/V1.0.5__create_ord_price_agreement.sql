-- =============================================
-- 鑫链云ERP系统 - 订单业务库
-- 数据库: xly_erp_order_db
-- 版本: V1.0.5
-- 说明: 创建价格协议主表(ord_price_agreement)和明细表(ord_price_agreement_item)
-- =============================================

-- 设置search_path到dev schema（开发环境）
SET search_path TO dev;

-- ============================================
-- 1. 价格协议主表
-- ============================================
CREATE TABLE IF NOT EXISTS ord_price_agreement (
    id BIGINT NOT NULL DEFAULT next_id(),
    agreement_no VARCHAR(50) NOT NULL,
    agreement_name VARCHAR(200) NOT NULL,
    customer_id BIGINT DEFAULT NULL,
    customer_name VARCHAR(200) DEFAULT NULL,
    agreement_type SMALLINT NOT NULL DEFAULT 1,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    agreement_status SMALLINT NOT NULL DEFAULT 1,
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
    CONSTRAINT pk_ord_price_agreement PRIMARY KEY (id)
);

-- 价格协议主表索引
CREATE INDEX IF NOT EXISTS idx_ord_price_agreement_customer_id ON dev.ord_price_agreement (customer_id);
CREATE INDEX IF NOT EXISTS idx_ord_price_agreement_status ON dev.ord_price_agreement (agreement_status);
CREATE INDEX IF NOT EXISTS idx_ord_price_agreement_type ON dev.ord_price_agreement (agreement_type);
CREATE INDEX IF NOT EXISTS idx_ord_price_agreement_date ON dev.ord_price_agreement (start_date, end_date);

-- 价格协议主表注释
COMMENT ON TABLE dev.ord_price_agreement IS '价格协议表';
COMMENT ON COLUMN dev.ord_price_agreement.id IS '主键ID';
COMMENT ON COLUMN dev.ord_price_agreement.agreement_no IS '协议编号';
COMMENT ON COLUMN dev.ord_price_agreement.agreement_name IS '协议名称';
COMMENT ON COLUMN dev.ord_price_agreement.customer_id IS '客户ID（NULL表示全局协议）';
COMMENT ON COLUMN dev.ord_price_agreement.customer_name IS '客户名称（冗余）';
COMMENT ON COLUMN dev.ord_price_agreement.agreement_type IS '协议类型：1-客户协议 2-全局协议 3-商品组协议';
COMMENT ON COLUMN dev.ord_price_agreement.start_date IS '生效开始日期';
COMMENT ON COLUMN dev.ord_price_agreement.end_date IS '生效结束日期';
COMMENT ON COLUMN dev.ord_price_agreement.agreement_status IS '协议状态：1-待生效 2-生效中 3-已过期 4-已取消';
COMMENT ON COLUMN dev.ord_price_agreement.approval_status IS '审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝';
COMMENT ON COLUMN dev.ord_price_agreement.approval_by IS '审批人ID';
COMMENT ON COLUMN dev.ord_price_agreement.approval_time IS '审批时间';
COMMENT ON COLUMN dev.ord_price_agreement.approval_remark IS '审批备注';
COMMENT ON COLUMN dev.ord_price_agreement.remark IS '备注';
COMMENT ON COLUMN dev.ord_price_agreement.created_at IS '创建时间';
COMMENT ON COLUMN dev.ord_price_agreement.created_by IS '创建人ID';
COMMENT ON COLUMN dev.ord_price_agreement.updated_at IS '更新时间';
COMMENT ON COLUMN dev.ord_price_agreement.updated_by IS '更新人ID';
COMMENT ON COLUMN dev.ord_price_agreement.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN dev.ord_price_agreement.version IS '乐观锁版本号';

-- ============================================
-- 2. 价格协议明细表
-- ============================================
CREATE TABLE IF NOT EXISTS ord_price_agreement_item (
    id BIGINT NOT NULL DEFAULT next_id(),
    agreement_id BIGINT NOT NULL,
    agreement_no VARCHAR(50) DEFAULT NULL,
    item_no INT NOT NULL,
    product_id BIGINT DEFAULT NULL,
    product_code VARCHAR(50) DEFAULT NULL,
    product_name VARCHAR(200) DEFAULT NULL,
    sku_id BIGINT DEFAULT NULL,
    sku_code VARCHAR(50) DEFAULT NULL,
    sku_name VARCHAR(200) DEFAULT NULL,
    category_id BIGINT DEFAULT NULL,
    category_name VARCHAR(100) DEFAULT NULL,
    price_type SMALLINT NOT NULL DEFAULT 1,
    agreement_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    min_price DECIMAL(18,4) DEFAULT NULL,
    max_price DECIMAL(18,4) DEFAULT NULL,
    discount_rate DECIMAL(5,2) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT DEFAULT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT DEFAULT NULL,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_price_agreement_item PRIMARY KEY (id)
);

-- 价格协议明细表索引
CREATE INDEX IF NOT EXISTS idx_ord_price_agreement_item_agreement_id ON dev.ord_price_agreement_item (agreement_id);
CREATE INDEX IF NOT EXISTS idx_ord_price_agreement_item_product_id ON dev.ord_price_agreement_item (product_id);
CREATE INDEX IF NOT EXISTS idx_ord_price_agreement_item_sku_id ON dev.ord_price_agreement_item (sku_id);
CREATE INDEX IF NOT EXISTS idx_ord_price_agreement_item_category_id ON dev.ord_price_agreement_item (category_id);

-- 价格协议明细表注释
COMMENT ON TABLE dev.ord_price_agreement_item IS '价格协议明细表';
COMMENT ON COLUMN dev.ord_price_agreement_item.id IS '主键ID';
COMMENT ON COLUMN dev.ord_price_agreement_item.agreement_id IS '协议ID';
COMMENT ON COLUMN dev.ord_price_agreement_item.agreement_no IS '协议编号（冗余）';
COMMENT ON COLUMN dev.ord_price_agreement_item.item_no IS '行号';
COMMENT ON COLUMN dev.ord_price_agreement_item.product_id IS '商品ID';
COMMENT ON COLUMN dev.ord_price_agreement_item.product_code IS '商品编码（冗余）';
COMMENT ON COLUMN dev.ord_price_agreement_item.product_name IS '商品名称（冗余）';
COMMENT ON COLUMN dev.ord_price_agreement_item.sku_id IS 'SKU ID';
COMMENT ON COLUMN dev.ord_price_agreement_item.sku_code IS 'SKU编码（冗余）';
COMMENT ON COLUMN dev.ord_price_agreement_item.sku_name IS 'SKU名称（冗余）';
COMMENT ON COLUMN dev.ord_price_agreement_item.category_id IS '商品分类ID（按分类定价时使用）';
COMMENT ON COLUMN dev.ord_price_agreement_item.category_name IS '商品分类名称（冗余）';
COMMENT ON COLUMN dev.ord_price_agreement_item.price_type IS '价格类型：1-固定价格 2-折扣率 3-价格区间';
COMMENT ON COLUMN dev.ord_price_agreement_item.agreement_price IS '协议价格';
COMMENT ON COLUMN dev.ord_price_agreement_item.min_price IS '最低价格';
COMMENT ON COLUMN dev.ord_price_agreement_item.max_price IS '最高价格';
COMMENT ON COLUMN dev.ord_price_agreement_item.discount_rate IS '折扣率（%）';
COMMENT ON COLUMN dev.ord_price_agreement_item.remark IS '备注';
COMMENT ON COLUMN dev.ord_price_agreement_item.created_at IS '创建时间';
COMMENT ON COLUMN dev.ord_price_agreement_item.created_by IS '创建人ID';
COMMENT ON COLUMN dev.ord_price_agreement_item.updated_at IS '更新时间';
COMMENT ON COLUMN dev.ord_price_agreement_item.updated_by IS '更新人ID';
COMMENT ON COLUMN dev.ord_price_agreement_item.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN dev.ord_price_agreement_item.version IS '乐观锁版本号';
