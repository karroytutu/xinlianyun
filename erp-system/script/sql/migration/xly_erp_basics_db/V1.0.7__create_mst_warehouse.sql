-- =============================================
-- 鑫链云ERP系统 - 基础资料库
-- 数据库: xly_erp_basics_db
-- 版本: V1.0.7
-- 说明: 创建仓库表 mst_warehouse
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建仓库表
CREATE TABLE IF NOT EXISTS mst_warehouse (
    id BIGINT NOT NULL DEFAULT next_id(),
    warehouse_code VARCHAR(50) NOT NULL,
    warehouse_name VARCHAR(100) NOT NULL,
    warehouse_type SMALLINT NOT NULL DEFAULT 1,
    address VARCHAR(500) DEFAULT NULL,
    province VARCHAR(50) DEFAULT NULL,
    city VARCHAR(50) DEFAULT NULL,
    district VARCHAR(50) DEFAULT NULL,
    manager_id BIGINT DEFAULT NULL,
    manager_name VARCHAR(50) DEFAULT NULL,
    manager_phone VARCHAR(20) DEFAULT NULL,
    capacity INT DEFAULT NULL,
    area DECIMAL(10,2) DEFAULT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_warehouse PRIMARY KEY (id),
    CONSTRAINT uk_mst_warehouse_code UNIQUE (warehouse_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_mst_warehouse_type ON mst_warehouse (warehouse_type);
CREATE INDEX IF NOT EXISTS idx_mst_warehouse_status ON mst_warehouse (status);

-- 添加表注释
COMMENT ON TABLE mst_warehouse IS '仓库表';

-- 添加字段注释
COMMENT ON COLUMN mst_warehouse.id IS '主键ID';
COMMENT ON COLUMN mst_warehouse.warehouse_code IS '仓库编码';
COMMENT ON COLUMN mst_warehouse.warehouse_name IS '仓库名称';
COMMENT ON COLUMN mst_warehouse.warehouse_type IS '类型：1-常温仓 2-冷藏仓 3-冷冻仓';
COMMENT ON COLUMN mst_warehouse.address IS '仓库地址';
COMMENT ON COLUMN mst_warehouse.province IS '省份';
COMMENT ON COLUMN mst_warehouse.city IS '城市';
COMMENT ON COLUMN mst_warehouse.district IS '区县';
COMMENT ON COLUMN mst_warehouse.manager_id IS '管理员ID';
COMMENT ON COLUMN mst_warehouse.manager_name IS '管理员姓名';
COMMENT ON COLUMN mst_warehouse.manager_phone IS '管理员电话';
COMMENT ON COLUMN mst_warehouse.capacity IS '库容量（SKU数）';
COMMENT ON COLUMN mst_warehouse.area IS '面积（平方米）';
COMMENT ON COLUMN mst_warehouse.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_warehouse.remark IS '备注';
COMMENT ON COLUMN mst_warehouse.created_at IS '创建时间';
COMMENT ON COLUMN mst_warehouse.created_by IS '创建人ID';
COMMENT ON COLUMN mst_warehouse.updated_at IS '更新时间';
COMMENT ON COLUMN mst_warehouse.updated_by IS '更新人ID';
COMMENT ON COLUMN mst_warehouse.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN mst_warehouse.version IS '乐观锁版本号';
