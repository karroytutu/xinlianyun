-- =============================================
-- 鑫链云ERP系统 - 仓储物流库
-- 数据库: xly_erp_wms_db
-- 版本: V1.0.4
-- 说明: 创建配送单表 wms_delivery
-- =============================================

-- 设置search_path
SET search_path TO public;

-- =============================================
-- 创建配送单表 wms_delivery
-- =============================================
CREATE TABLE IF NOT EXISTS wms_delivery (
    id BIGINT NOT NULL DEFAULT next_id(),
    delivery_no VARCHAR(30) NOT NULL,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(30) NOT NULL,
    outbound_id BIGINT NOT NULL,
    outbound_no VARCHAR(30) NOT NULL,
    warehouse_id BIGINT NOT NULL,
    warehouse_name VARCHAR(100) DEFAULT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200) DEFAULT NULL,
    customer_phone VARCHAR(20) DEFAULT NULL,
    destination VARCHAR(500) NOT NULL,
    delivery_person_id BIGINT DEFAULT NULL,
    delivery_person VARCHAR(50) DEFAULT NULL,
    delivery_phone VARCHAR(20) DEFAULT NULL,
    vehicle_id BIGINT DEFAULT NULL,
    vehicle_no VARCHAR(20) DEFAULT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    total_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    shipped_at TIMESTAMP DEFAULT NULL,
    delivered_at TIMESTAMP DEFAULT NULL,
    signed_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    signed_by VARCHAR(50) DEFAULT NULL,
    signed_at TIMESTAMP DEFAULT NULL,
    sign_remark VARCHAR(500) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_wms_delivery PRIMARY KEY (id),
    CONSTRAINT uk_wms_delivery_no UNIQUE (delivery_no),
    CONSTRAINT chk_delivery_status CHECK (status IN (1, 2, 3, 4))
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_delivery_order_id ON wms_delivery (order_id);
CREATE INDEX IF NOT EXISTS idx_wms_delivery_outbound_id ON wms_delivery (outbound_id);
CREATE INDEX IF NOT EXISTS idx_wms_delivery_status ON wms_delivery (status);
CREATE INDEX IF NOT EXISTS idx_wms_delivery_customer_id ON wms_delivery (customer_id);

-- 添加表注释
COMMENT ON TABLE wms_delivery IS '配送单表';

-- 添加字段注释
COMMENT ON COLUMN wms_delivery.id IS '主键ID';
COMMENT ON COLUMN wms_delivery.delivery_no IS '配送单号，格式DL202603300001';
COMMENT ON COLUMN wms_delivery.order_id IS '订单ID，关联ord_sales_order';
COMMENT ON COLUMN wms_delivery.order_no IS '订单编号';
COMMENT ON COLUMN wms_delivery.outbound_id IS '出库单ID，关联wms_outbound';
COMMENT ON COLUMN wms_delivery.outbound_no IS '出库单编号';
COMMENT ON COLUMN wms_delivery.warehouse_id IS '仓库ID';
COMMENT ON COLUMN wms_delivery.warehouse_name IS '仓库名称（冗余字段）';
COMMENT ON COLUMN wms_delivery.customer_id IS '客户ID';
COMMENT ON COLUMN wms_delivery.customer_name IS '客户名称（冗余字段）';
COMMENT ON COLUMN wms_delivery.customer_phone IS '客户电话';
COMMENT ON COLUMN wms_delivery.destination IS '配送地址';
COMMENT ON COLUMN wms_delivery.delivery_person_id IS '配送员ID';
COMMENT ON COLUMN wms_delivery.delivery_person IS '配送员姓名';
COMMENT ON COLUMN wms_delivery.delivery_phone IS '配送员电话';
COMMENT ON COLUMN wms_delivery.vehicle_id IS '车辆ID，关联mst_vehicle';
COMMENT ON COLUMN wms_delivery.vehicle_no IS '车牌号';
COMMENT ON COLUMN wms_delivery.status IS '状态：1-待发货 2-配送中 3-已送达 4-签收异常';
COMMENT ON COLUMN wms_delivery.total_qty IS '配送总数量';
COMMENT ON COLUMN wms_delivery.shipped_at IS '发货时间';
COMMENT ON COLUMN wms_delivery.delivered_at IS '送达时间';
COMMENT ON COLUMN wms_delivery.signed_qty IS '签收数量';
COMMENT ON COLUMN wms_delivery.signed_by IS '签收人';
COMMENT ON COLUMN wms_delivery.signed_at IS '签收时间';
COMMENT ON COLUMN wms_delivery.sign_remark IS '签收备注';
COMMENT ON COLUMN wms_delivery.remark IS '备注';
COMMENT ON COLUMN wms_delivery.created_at IS '创建时间';
COMMENT ON COLUMN wms_delivery.created_by IS '创建人ID';
COMMENT ON COLUMN wms_delivery.updated_at IS '更新时间';
COMMENT ON COLUMN wms_delivery.updated_by IS '更新人ID';
COMMENT ON COLUMN wms_delivery.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN wms_delivery.version IS '乐观锁版本号';
