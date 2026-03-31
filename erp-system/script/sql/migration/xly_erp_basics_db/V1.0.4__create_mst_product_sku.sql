-- =============================================
-- 鑫链云ERP系统 - 基础资料库
-- 数据库: xly_erp_basics_db
-- 版本: V1.0.4
-- 说明: 创建商品SKU表 mst_product_sku
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建商品SKU表
CREATE TABLE IF NOT EXISTS mst_product_sku (
    id BIGINT NOT NULL DEFAULT next_id(),
    sku_code VARCHAR(50) NOT NULL,
    sku_name VARCHAR(200) NOT NULL,
    product_id BIGINT NOT NULL,
    product_code VARCHAR(50) DEFAULT NULL,
    product_name VARCHAR(200) DEFAULT NULL,
    spec VARCHAR(200) DEFAULT NULL,
    barcode VARCHAR(50) DEFAULT NULL,
    unit VARCHAR(20) NOT NULL,
    sale_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    cost_price DECIMAL(18,4) DEFAULT NULL,
    is_default SMALLINT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_product_sku PRIMARY KEY (id),
    CONSTRAINT uk_mst_product_sku_code UNIQUE (sku_code),
    CONSTRAINT uk_mst_product_sku_barcode UNIQUE (barcode)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_mst_product_sku_product_id ON mst_product_sku (product_id);
CREATE INDEX IF NOT EXISTS idx_mst_product_sku_status ON mst_product_sku (status);

-- 添加表注释
COMMENT ON TABLE mst_product_sku IS '商品SKU表';

-- 添加字段注释
COMMENT ON COLUMN mst_product_sku.id IS '主键ID';
COMMENT ON COLUMN mst_product_sku.sku_code IS 'SKU编码';
COMMENT ON COLUMN mst_product_sku.sku_name IS 'SKU名称';
COMMENT ON COLUMN mst_product_sku.product_id IS '商品ID';
COMMENT ON COLUMN mst_product_sku.product_code IS '商品编码';
COMMENT ON COLUMN mst_product_sku.product_name IS '商品名称';
COMMENT ON COLUMN mst_product_sku.spec IS '规格描述';
COMMENT ON COLUMN mst_product_sku.barcode IS '条形码';
COMMENT ON COLUMN mst_product_sku.unit IS '单位';
COMMENT ON COLUMN mst_product_sku.sale_price IS '销售价格';
COMMENT ON COLUMN mst_product_sku.cost_price IS '成本价';
COMMENT ON COLUMN mst_product_sku.is_default IS '是否默认SKU：1-是 0-否';
COMMENT ON COLUMN mst_product_sku.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_product_sku.remark IS '备注';
COMMENT ON COLUMN mst_product_sku.created_at IS '创建时间';
COMMENT ON COLUMN mst_product_sku.created_by IS '创建人ID';
COMMENT ON COLUMN mst_product_sku.updated_at IS '更新时间';
COMMENT ON COLUMN mst_product_sku.updated_by IS '更新人ID';
COMMENT ON COLUMN mst_product_sku.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN mst_product_sku.version IS '乐观锁版本号';
