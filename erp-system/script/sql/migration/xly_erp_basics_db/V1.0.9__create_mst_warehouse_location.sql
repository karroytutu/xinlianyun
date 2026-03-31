-- =============================================
-- 鑫链云ERP系统 - 基础资料库
-- 数据库: xly_erp_basics_db
-- 版本: V1.0.9
-- 说明: 创建库位表 mst_warehouse_location
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建库位表
CREATE TABLE IF NOT EXISTS mst_warehouse_location (
    id BIGINT NOT NULL DEFAULT next_id(),
    location_code VARCHAR(50) NOT NULL,
    location_name VARCHAR(100) NOT NULL,
    warehouse_id BIGINT NOT NULL,
    zone_id BIGINT NOT NULL,
    row_no VARCHAR(10) DEFAULT NULL,
    column_no VARCHAR(10) DEFAULT NULL,
    layer_no VARCHAR(10) DEFAULT NULL,
    location_type SMALLINT NOT NULL DEFAULT 1,
    max_weight DECIMAL(10,2) DEFAULT NULL,
    max_volume DECIMAL(10,2) DEFAULT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    current_product_id BIGINT DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_warehouse_location PRIMARY KEY (id),
    CONSTRAINT uk_mst_warehouse_location_code UNIQUE (warehouse_id, location_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_mst_warehouse_location_warehouse_id ON mst_warehouse_location (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_mst_warehouse_location_zone_id ON mst_warehouse_location (zone_id);
CREATE INDEX IF NOT EXISTS idx_mst_warehouse_location_status ON mst_warehouse_location (status);

-- 添加表注释
COMMENT ON TABLE mst_warehouse_location IS '库位表';

-- 添加字段注释
COMMENT ON COLUMN mst_warehouse_location.id IS '主键ID';
COMMENT ON COLUMN mst_warehouse_location.location_code IS '库位编码';
COMMENT ON COLUMN mst_warehouse_location.location_name IS '库位名称';
COMMENT ON COLUMN mst_warehouse_location.warehouse_id IS '所属仓库ID';
COMMENT ON COLUMN mst_warehouse_location.zone_id IS '所属库区ID';
COMMENT ON COLUMN mst_warehouse_location.row_no IS '排号';
COMMENT ON COLUMN mst_warehouse_location.column_no IS '列号';
COMMENT ON COLUMN mst_warehouse_location.layer_no IS '层号';
COMMENT ON COLUMN mst_warehouse_location.location_type IS '库位类型：1-普通 2-大件 3-拣选 4-地堆';
COMMENT ON COLUMN mst_warehouse_location.max_weight IS '最大承重（kg）';
COMMENT ON COLUMN mst_warehouse_location.max_volume IS '最大体积（m³）';
COMMENT ON COLUMN mst_warehouse_location.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_warehouse_location.current_product_id IS '当前存放商品ID';
COMMENT ON COLUMN mst_warehouse_location.remark IS '备注';
COMMENT ON COLUMN mst_warehouse_location.created_at IS '创建时间';
COMMENT ON COLUMN mst_warehouse_location.created_by IS '创建人ID';
COMMENT ON COLUMN mst_warehouse_location.updated_at IS '更新时间';
COMMENT ON COLUMN mst_warehouse_location.updated_by IS '更新人ID';
COMMENT ON COLUMN mst_warehouse_location.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN mst_warehouse_location.version IS '乐观锁版本号';
