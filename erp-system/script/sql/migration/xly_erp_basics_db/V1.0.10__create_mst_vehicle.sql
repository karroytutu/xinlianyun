-- =============================================
-- 鑫链云ERP系统 - 基础资料库
-- 数据库: xly_erp_basics_db
-- 版本: V1.0.10
-- 说明: 创建车辆表 mst_vehicle
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建车辆表
CREATE TABLE IF NOT EXISTS mst_vehicle (
    id BIGINT NOT NULL DEFAULT next_id(),
    vehicle_code VARCHAR(50) NOT NULL,
    plate_number VARCHAR(20) NOT NULL,
    vehicle_type SMALLINT NOT NULL DEFAULT 1,
    driver_name VARCHAR(50) DEFAULT NULL,
    driver_phone VARCHAR(20) DEFAULT NULL,
    load_capacity DECIMAL(10,2) DEFAULT NULL,
    volume_capacity DECIMAL(10,2) DEFAULT NULL,
    warehouse_id BIGINT DEFAULT NULL,
    warehouse_name VARCHAR(100) DEFAULT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_vehicle PRIMARY KEY (id),
    CONSTRAINT uk_mst_vehicle_code UNIQUE (vehicle_code),
    CONSTRAINT uk_mst_vehicle_plate UNIQUE (plate_number)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_mst_vehicle_warehouse_id ON mst_vehicle (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_mst_vehicle_status ON mst_vehicle (status);

-- 添加表注释
COMMENT ON TABLE mst_vehicle IS '车辆表';

-- 添加字段注释
COMMENT ON COLUMN mst_vehicle.id IS '主键ID';
COMMENT ON COLUMN mst_vehicle.vehicle_code IS '车辆编码';
COMMENT ON COLUMN mst_vehicle.plate_number IS '车牌号';
COMMENT ON COLUMN mst_vehicle.vehicle_type IS '类型：1-厢式货车 2-面包车 3-冷链车';
COMMENT ON COLUMN mst_vehicle.driver_name IS '司机姓名';
COMMENT ON COLUMN mst_vehicle.driver_phone IS '司机电话';
COMMENT ON COLUMN mst_vehicle.load_capacity IS '载重（吨）';
COMMENT ON COLUMN mst_vehicle.volume_capacity IS '容积（立方米）';
COMMENT ON COLUMN mst_vehicle.warehouse_id IS '所属仓库ID';
COMMENT ON COLUMN mst_vehicle.warehouse_name IS '所属仓库名称';
COMMENT ON COLUMN mst_vehicle.status IS '状态：1-可用 0-停用';
COMMENT ON COLUMN mst_vehicle.remark IS '备注';
COMMENT ON COLUMN mst_vehicle.created_at IS '创建时间';
COMMENT ON COLUMN mst_vehicle.created_by IS '创建人ID';
COMMENT ON COLUMN mst_vehicle.updated_at IS '更新时间';
COMMENT ON COLUMN mst_vehicle.updated_by IS '更新人ID';
COMMENT ON COLUMN mst_vehicle.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN mst_vehicle.version IS '乐观锁版本号';
