-- =============================================
-- 鑫链云ERP系统 - 基础资料库
-- 数据库: xly_erp_basics_db
-- 版本: V1.0.8
-- 说明: 创建库区表 mst_warehouse_zone
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建库区表
CREATE TABLE IF NOT EXISTS mst_warehouse_zone (
    id BIGINT NOT NULL DEFAULT next_id(),
    zone_code VARCHAR(50) NOT NULL,
    zone_name VARCHAR(100) NOT NULL,
    warehouse_id BIGINT NOT NULL,
    zone_type SMALLINT NOT NULL DEFAULT 1,
    area DECIMAL(10,2) DEFAULT NULL,
    capacity INT DEFAULT NULL,
    temperature_min DECIMAL(5,1) DEFAULT NULL,
    temperature_max DECIMAL(5,1) DEFAULT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_warehouse_zone PRIMARY KEY (id),
    CONSTRAINT uk_mst_warehouse_zone_code UNIQUE (warehouse_id, zone_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_mst_warehouse_zone_warehouse_id ON mst_warehouse_zone (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_mst_warehouse_zone_status ON mst_warehouse_zone (status);

-- 添加表注释
COMMENT ON TABLE mst_warehouse_zone IS '库区表';

-- 添加字段注释
COMMENT ON COLUMN mst_warehouse_zone.id IS '主键ID';
COMMENT ON COLUMN mst_warehouse_zone.zone_code IS '库区编码';
COMMENT ON COLUMN mst_warehouse_zone.zone_name IS '库区名称';
COMMENT ON COLUMN mst_warehouse_zone.warehouse_id IS '所属仓库ID';
COMMENT ON COLUMN mst_warehouse_zone.zone_type IS '库区类型：1-存储区 2-拣货区 3-收货区 4-发货区 5-退货区';
COMMENT ON COLUMN mst_warehouse_zone.area IS '面积';
COMMENT ON COLUMN mst_warehouse_zone.capacity IS '容量';
COMMENT ON COLUMN mst_warehouse_zone.temperature_min IS '最低温度';
COMMENT ON COLUMN mst_warehouse_zone.temperature_max IS '最高温度';
COMMENT ON COLUMN mst_warehouse_zone.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_warehouse_zone.remark IS '备注';
COMMENT ON COLUMN mst_warehouse_zone.created_at IS '创建时间';
COMMENT ON COLUMN mst_warehouse_zone.created_by IS '创建人ID';
COMMENT ON COLUMN mst_warehouse_zone.updated_at IS '更新时间';
COMMENT ON COLUMN mst_warehouse_zone.updated_by IS '更新人ID';
COMMENT ON COLUMN mst_warehouse_zone.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN mst_warehouse_zone.version IS '乐观锁版本号';
