-- =============================================
-- 鑫链云ERP系统 - 基础资料库
-- 数据库: xly_erp_basics_db
-- 版本: V1.0.2
-- 说明: 创建商品分类表 mst_product_category
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建商品分类表
CREATE TABLE IF NOT EXISTS mst_product_category (
    id BIGINT NOT NULL DEFAULT next_id(),
    category_code VARCHAR(50) NOT NULL,
    category_name VARCHAR(100) NOT NULL,
    parent_id BIGINT DEFAULT NULL,
    parent_path VARCHAR(500) DEFAULT NULL,
    level INT NOT NULL DEFAULT 1,
    sort_order INT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_product_category PRIMARY KEY (id),
    CONSTRAINT uk_mst_product_category_code UNIQUE (category_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_mst_product_category_parent_id ON mst_product_category (parent_id);
CREATE INDEX IF NOT EXISTS idx_mst_product_category_status ON mst_product_category (status);

-- 添加表注释
COMMENT ON TABLE mst_product_category IS '商品分类表';

-- 添加字段注释
COMMENT ON COLUMN mst_product_category.id IS '主键ID';
COMMENT ON COLUMN mst_product_category.category_code IS '分类编码';
COMMENT ON COLUMN mst_product_category.category_name IS '分类名称';
COMMENT ON COLUMN mst_product_category.parent_id IS '父分类ID';
COMMENT ON COLUMN mst_product_category.parent_path IS '父级路径';
COMMENT ON COLUMN mst_product_category.level IS '层级深度（1-3级限制）';
COMMENT ON COLUMN mst_product_category.sort_order IS '排序号';
COMMENT ON COLUMN mst_product_category.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_product_category.remark IS '备注';
COMMENT ON COLUMN mst_product_category.created_at IS '创建时间';
COMMENT ON COLUMN mst_product_category.created_by IS '创建人ID';
COMMENT ON COLUMN mst_product_category.updated_at IS '更新时间';
COMMENT ON COLUMN mst_product_category.updated_by IS '更新人ID';
COMMENT ON COLUMN mst_product_category.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN mst_product_category.version IS '乐观锁版本号';
