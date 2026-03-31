-- =============================================
-- 鑫链云ERP系统 - 基础资料库
-- 数据库: xly_erp_basics_db
-- 版本: V1.0.3
-- 说明: 创建商品主表 mst_product
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建商品主表
CREATE TABLE IF NOT EXISTS mst_product (
    id BIGINT NOT NULL DEFAULT next_id(),
    product_code VARCHAR(50) NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    category_id BIGINT DEFAULT NULL,
    category_name VARCHAR(100) DEFAULT NULL,
    brand VARCHAR(100) DEFAULT NULL,
    origin VARCHAR(100) DEFAULT NULL,
    base_unit VARCHAR(20) NOT NULL,
    default_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    cost_price DECIMAL(18,4) DEFAULT NULL,
    image_url VARCHAR(500) DEFAULT NULL,
    description TEXT DEFAULT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_product PRIMARY KEY (id),
    CONSTRAINT uk_mst_product_code UNIQUE (product_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_mst_product_category_id ON mst_product (category_id);
CREATE INDEX IF NOT EXISTS idx_mst_product_status ON mst_product (status);
CREATE INDEX IF NOT EXISTS idx_mst_product_name ON mst_product (product_name);

-- 添加表注释
COMMENT ON TABLE mst_product IS '商品主表';

-- 添加字段注释
COMMENT ON COLUMN mst_product.id IS '主键ID';
COMMENT ON COLUMN mst_product.product_code IS '商品编码';
COMMENT ON COLUMN mst_product.product_name IS '商品名称';
COMMENT ON COLUMN mst_product.category_id IS '分类ID';
COMMENT ON COLUMN mst_product.category_name IS '分类名称';
COMMENT ON COLUMN mst_product.brand IS '品牌';
COMMENT ON COLUMN mst_product.origin IS '产地';
COMMENT ON COLUMN mst_product.base_unit IS '基本单位';
COMMENT ON COLUMN mst_product.default_price IS '默认销售价格';
COMMENT ON COLUMN mst_product.cost_price IS '成本价';
COMMENT ON COLUMN mst_product.image_url IS '商品图片URL';
COMMENT ON COLUMN mst_product.description IS '商品描述';
COMMENT ON COLUMN mst_product.status IS '状态：1-上架 0-下架';
COMMENT ON COLUMN mst_product.remark IS '备注';
COMMENT ON COLUMN mst_product.created_at IS '创建时间';
COMMENT ON COLUMN mst_product.created_by IS '创建人ID';
COMMENT ON COLUMN mst_product.updated_at IS '更新时间';
COMMENT ON COLUMN mst_product.updated_by IS '更新人ID';
COMMENT ON COLUMN mst_product.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN mst_product.version IS '乐观锁版本号';
