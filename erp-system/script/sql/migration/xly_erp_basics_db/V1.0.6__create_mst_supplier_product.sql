-- =============================================
-- 鑫链云ERP系统 - 基础资料库
-- 数据库: xly_erp_basics_db
-- 版本: V1.0.6
-- 说明: 创建供应商-商品关联表 mst_supplier_product
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建供应商-商品关联表
CREATE TABLE IF NOT EXISTS mst_supplier_product (
    id BIGINT NOT NULL DEFAULT next_id(),
    supplier_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    supply_price DECIMAL(18,4) DEFAULT NULL,
    min_order_qty INT DEFAULT NULL,
    lead_time INT DEFAULT NULL,
    is_primary SMALLINT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_supplier_product PRIMARY KEY (id),
    CONSTRAINT uk_mst_supplier_product UNIQUE (supplier_id, product_id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_mst_supplier_product_supplier_id ON mst_supplier_product (supplier_id);
CREATE INDEX IF NOT EXISTS idx_mst_supplier_product_product_id ON mst_supplier_product (product_id);

-- 添加表注释
COMMENT ON TABLE mst_supplier_product IS '供应商-商品关联表';

-- 添加字段注释
COMMENT ON COLUMN mst_supplier_product.id IS '主键ID';
COMMENT ON COLUMN mst_supplier_product.supplier_id IS '供应商ID';
COMMENT ON COLUMN mst_supplier_product.product_id IS '商品ID';
COMMENT ON COLUMN mst_supplier_product.supply_price IS '供应价格';
COMMENT ON COLUMN mst_supplier_product.min_order_qty IS '最小订货量';
COMMENT ON COLUMN mst_supplier_product.lead_time IS '供货周期（天）';
COMMENT ON COLUMN mst_supplier_product.is_primary IS '是否主供应商：1-是 0-否';
COMMENT ON COLUMN mst_supplier_product.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_supplier_product.remark IS '备注';
COMMENT ON COLUMN mst_supplier_product.created_at IS '创建时间';
COMMENT ON COLUMN mst_supplier_product.created_by IS '创建人ID';
COMMENT ON COLUMN mst_supplier_product.updated_at IS '更新时间';
COMMENT ON COLUMN mst_supplier_product.updated_by IS '更新人ID';
COMMENT ON COLUMN mst_supplier_product.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN mst_supplier_product.version IS '乐观锁版本号';
