-- =============================================
-- 鑫链云ERP系统 - 仓储物流库
-- 数据库: xly_erp_wms_db
-- 版本: V1.0.2
-- 说明: 创建出库单表 wms_outbound 和出库单明细表 wms_outbound_item
-- =============================================

-- 设置search_path
SET search_path TO public;

-- =============================================
-- 创建出库单表 wms_outbound
-- =============================================
CREATE TABLE IF NOT EXISTS wms_outbound (
    id BIGINT NOT NULL DEFAULT next_id(),
    outbound_no VARCHAR(30) NOT NULL,
    warehouse_id BIGINT NOT NULL,
    warehouse_name VARCHAR(100) DEFAULT NULL,
    outbound_type SMALLINT NOT NULL,
    order_id BIGINT DEFAULT NULL,
    order_no VARCHAR(30) DEFAULT NULL,
    customer_id BIGINT DEFAULT NULL,
    customer_name VARCHAR(200) DEFAULT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    total_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    picked_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    shipped_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    reserve_id BIGINT DEFAULT NULL,
    picked_at TIMESTAMP DEFAULT NULL,
    shipped_at TIMESTAMP DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_wms_outbound PRIMARY KEY (id),
    CONSTRAINT uk_wms_outbound_no UNIQUE (outbound_no),
    CONSTRAINT chk_outbound_type CHECK (outbound_type IN (1, 2, 3)),
    CONSTRAINT chk_outbound_status CHECK (status IN (1, 2, 3, 4, 5, 6, 7, 8))
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_outbound_warehouse_id ON wms_outbound (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_wms_outbound_order_id ON wms_outbound (order_id);
CREATE INDEX IF NOT EXISTS idx_wms_outbound_status ON wms_outbound (status);
CREATE INDEX IF NOT EXISTS idx_wms_outbound_created_at ON wms_outbound (created_at);

-- 添加表注释
COMMENT ON TABLE wms_outbound IS '出库单表';

-- 添加字段注释
COMMENT ON COLUMN wms_outbound.id IS '主键ID';
COMMENT ON COLUMN wms_outbound.outbound_no IS '出库单号，格式OUT202603300001';
COMMENT ON COLUMN wms_outbound.warehouse_id IS '仓库ID，关联mst_warehouse';
COMMENT ON COLUMN wms_outbound.warehouse_name IS '仓库名称（冗余字段）';
COMMENT ON COLUMN wms_outbound.outbound_type IS '出库类型：1-销售出库 2-调拨出库 3-报损出库';
COMMENT ON COLUMN wms_outbound.order_id IS '关联订单ID（销售出库时填写）';
COMMENT ON COLUMN wms_outbound.order_no IS '关联订单编号';
COMMENT ON COLUMN wms_outbound.customer_id IS '客户ID（销售出库时填写）';
COMMENT ON COLUMN wms_outbound.customer_name IS '客户名称（冗余字段）';
COMMENT ON COLUMN wms_outbound.status IS '状态：1-草稿 2-待拣货 3-拣货中 4-待核对 5-已发货 6-配送中 7-已送达 8-已取消';
COMMENT ON COLUMN wms_outbound.total_qty IS '总数量';
COMMENT ON COLUMN wms_outbound.picked_qty IS '已拣货数量';
COMMENT ON COLUMN wms_outbound.shipped_qty IS '已发货数量';
COMMENT ON COLUMN wms_outbound.reserve_id IS '库存预留ID';
COMMENT ON COLUMN wms_outbound.picked_at IS '拣货完成时间';
COMMENT ON COLUMN wms_outbound.shipped_at IS '发货时间';
COMMENT ON COLUMN wms_outbound.remark IS '备注';
COMMENT ON COLUMN wms_outbound.created_at IS '创建时间';
COMMENT ON COLUMN wms_outbound.created_by IS '创建人ID';
COMMENT ON COLUMN wms_outbound.updated_at IS '更新时间';
COMMENT ON COLUMN wms_outbound.updated_by IS '更新人ID';
COMMENT ON COLUMN wms_outbound.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN wms_outbound.version IS '乐观锁版本号';

-- =============================================
-- 创建出库单明细表 wms_outbound_item
-- =============================================
CREATE TABLE IF NOT EXISTS wms_outbound_item (
    id BIGINT NOT NULL DEFAULT next_id(),
    outbound_id BIGINT NOT NULL,
    outbound_no VARCHAR(30) NOT NULL,
    sku_id BIGINT NOT NULL,
    sku_code VARCHAR(50) DEFAULT NULL,
    sku_name VARCHAR(200) DEFAULT NULL,
    unit VARCHAR(20) DEFAULT NULL,
    batch_no VARCHAR(30) DEFAULT NULL,
    quantity DECIMAL(18,4) NOT NULL,
    picked_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    shipped_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    location_code VARCHAR(50) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_wms_outbound_item PRIMARY KEY (id),
    CONSTRAINT fk_outbound_item_outbound FOREIGN KEY (outbound_id) REFERENCES wms_outbound(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_outbound_item_outbound_id ON wms_outbound_item (outbound_id);
CREATE INDEX IF NOT EXISTS idx_wms_outbound_item_sku_id ON wms_outbound_item (sku_id);

-- 添加表注释
COMMENT ON TABLE wms_outbound_item IS '出库单明细表';

-- 添加字段注释
COMMENT ON COLUMN wms_outbound_item.id IS '主键ID';
COMMENT ON COLUMN wms_outbound_item.outbound_id IS '出库单ID，关联wms_outbound';
COMMENT ON COLUMN wms_outbound_item.outbound_no IS '出库单号（冗余字段）';
COMMENT ON COLUMN wms_outbound_item.sku_id IS 'SKU ID，关联mst_product_sku';
COMMENT ON COLUMN wms_outbound_item.sku_code IS 'SKU编码（冗余字段）';
COMMENT ON COLUMN wms_outbound_item.sku_name IS 'SKU名称（冗余字段）';
COMMENT ON COLUMN wms_outbound_item.unit IS '单位';
COMMENT ON COLUMN wms_outbound_item.batch_no IS '批次号（指定批次出库时填写）';
COMMENT ON COLUMN wms_outbound_item.quantity IS '需求数量';
COMMENT ON COLUMN wms_outbound_item.picked_qty IS '已拣货数量';
COMMENT ON COLUMN wms_outbound_item.shipped_qty IS '已发货数量';
COMMENT ON COLUMN wms_outbound_item.location_code IS '拣货库位编码';
COMMENT ON COLUMN wms_outbound_item.remark IS '备注';
COMMENT ON COLUMN wms_outbound_item.created_at IS '创建时间';
COMMENT ON COLUMN wms_outbound_item.created_by IS '创建人ID';
COMMENT ON COLUMN wms_outbound_item.updated_at IS '更新时间';
COMMENT ON COLUMN wms_outbound_item.updated_by IS '更新人ID';
COMMENT ON COLUMN wms_outbound_item.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN wms_outbound_item.version IS '乐观锁版本号';
