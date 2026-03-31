-- =============================================
-- 鑫链云ERP系统 - 仓储物流库
-- 数据库: xly_erp_wms_db
-- 版本: V1.0.1
-- 说明: 创建入库单表 wms_inbound 和入库单明细表 wms_inbound_item
-- =============================================

-- 设置search_path
SET search_path TO public;

-- =============================================
-- 创建入库单表 wms_inbound
-- =============================================
CREATE TABLE IF NOT EXISTS wms_inbound (
    id BIGINT NOT NULL DEFAULT next_id(),
    inbound_no VARCHAR(30) NOT NULL,
    warehouse_id BIGINT NOT NULL,
    warehouse_name VARCHAR(100) DEFAULT NULL,
    inbound_type SMALLINT NOT NULL,
    source_id BIGINT DEFAULT NULL,
    source_no VARCHAR(30) DEFAULT NULL,
    supplier_id BIGINT DEFAULT NULL,
    supplier_name VARCHAR(100) DEFAULT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    total_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    total_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    received_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    received_at TIMESTAMP DEFAULT NULL,
    completed_at TIMESTAMP DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_wms_inbound PRIMARY KEY (id),
    CONSTRAINT uk_wms_inbound_no UNIQUE (inbound_no),
    CONSTRAINT chk_inbound_type CHECK (inbound_type IN (1, 2, 3)),
    CONSTRAINT chk_inbound_status CHECK (status IN (1, 2, 3, 4, 5))
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_inbound_warehouse_id ON wms_inbound (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_wms_inbound_status ON wms_inbound (status);
CREATE INDEX IF NOT EXISTS idx_wms_inbound_source_id ON wms_inbound (source_id);
CREATE INDEX IF NOT EXISTS idx_wms_inbound_created_at ON wms_inbound (created_at);

-- 添加表注释
COMMENT ON TABLE wms_inbound IS '入库单表';

-- 添加字段注释
COMMENT ON COLUMN wms_inbound.id IS '主键ID';
COMMENT ON COLUMN wms_inbound.inbound_no IS '入库单号，格式IN202603300001';
COMMENT ON COLUMN wms_inbound.warehouse_id IS '仓库ID，关联mst_warehouse';
COMMENT ON COLUMN wms_inbound.warehouse_name IS '仓库名称（冗余字段）';
COMMENT ON COLUMN wms_inbound.inbound_type IS '入库类型：1-采购入库 2-退货入库 3-调拨入库';
COMMENT ON COLUMN wms_inbound.source_id IS '来源单据ID（采购订单ID/退货单ID等）';
COMMENT ON COLUMN wms_inbound.source_no IS '来源单据编号';
COMMENT ON COLUMN wms_inbound.supplier_id IS '供应商ID（采购入库时填写）';
COMMENT ON COLUMN wms_inbound.supplier_name IS '供应商名称（冗余字段）';
COMMENT ON COLUMN wms_inbound.status IS '状态：1-草稿 2-待收货 3-收货中 4-已完成 5-已取消';
COMMENT ON COLUMN wms_inbound.total_qty IS '预期总数量';
COMMENT ON COLUMN wms_inbound.total_amount IS '总金额';
COMMENT ON COLUMN wms_inbound.received_qty IS '已收货数量';
COMMENT ON COLUMN wms_inbound.received_at IS '最后收货时间';
COMMENT ON COLUMN wms_inbound.completed_at IS '完成时间';
COMMENT ON COLUMN wms_inbound.remark IS '备注';
COMMENT ON COLUMN wms_inbound.created_at IS '创建时间';
COMMENT ON COLUMN wms_inbound.created_by IS '创建人ID';
COMMENT ON COLUMN wms_inbound.updated_at IS '更新时间';
COMMENT ON COLUMN wms_inbound.updated_by IS '更新人ID';
COMMENT ON COLUMN wms_inbound.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN wms_inbound.version IS '乐观锁版本号';

-- =============================================
-- 创建入库单明细表 wms_inbound_item
-- =============================================
CREATE TABLE IF NOT EXISTS wms_inbound_item (
    id BIGINT NOT NULL DEFAULT next_id(),
    inbound_id BIGINT NOT NULL,
    inbound_no VARCHAR(30) NOT NULL,
    sku_id BIGINT NOT NULL,
    sku_code VARCHAR(50) DEFAULT NULL,
    sku_name VARCHAR(200) DEFAULT NULL,
    unit VARCHAR(20) DEFAULT NULL,
    batch_no VARCHAR(30) DEFAULT NULL,
    production_date DATE DEFAULT NULL,
    expiry_date DATE DEFAULT NULL,
    expect_qty DECIMAL(18,4) NOT NULL,
    received_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    unit_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    location_code VARCHAR(50) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_wms_inbound_item PRIMARY KEY (id),
    CONSTRAINT fk_inbound_item_inbound FOREIGN KEY (inbound_id) REFERENCES wms_inbound(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_inbound_item_inbound_id ON wms_inbound_item (inbound_id);
CREATE INDEX IF NOT EXISTS idx_wms_inbound_item_sku_id ON wms_inbound_item (sku_id);
CREATE INDEX IF NOT EXISTS idx_wms_inbound_item_batch_no ON wms_inbound_item (batch_no);

-- 添加表注释
COMMENT ON TABLE wms_inbound_item IS '入库单明细表';

-- 添加字段注释
COMMENT ON COLUMN wms_inbound_item.id IS '主键ID';
COMMENT ON COLUMN wms_inbound_item.inbound_id IS '入库单ID，关联wms_inbound';
COMMENT ON COLUMN wms_inbound_item.inbound_no IS '入库单号（冗余字段）';
COMMENT ON COLUMN wms_inbound_item.sku_id IS 'SKU ID，关联mst_product_sku';
COMMENT ON COLUMN wms_inbound_item.sku_code IS 'SKU编码（冗余字段）';
COMMENT ON COLUMN wms_inbound_item.sku_name IS 'SKU名称（冗余字段）';
COMMENT ON COLUMN wms_inbound_item.unit IS '单位';
COMMENT ON COLUMN wms_inbound_item.batch_no IS '批次号';
COMMENT ON COLUMN wms_inbound_item.production_date IS '生产日期';
COMMENT ON COLUMN wms_inbound_item.expiry_date IS '有效期至';
COMMENT ON COLUMN wms_inbound_item.expect_qty IS '预期数量';
COMMENT ON COLUMN wms_inbound_item.received_qty IS '已收货数量';
COMMENT ON COLUMN wms_inbound_item.unit_price IS '单价';
COMMENT ON COLUMN wms_inbound_item.amount IS '金额（received_qty * unit_price）';
COMMENT ON COLUMN wms_inbound_item.location_code IS '库位编码';
COMMENT ON COLUMN wms_inbound_item.remark IS '备注';
COMMENT ON COLUMN wms_inbound_item.created_at IS '创建时间';
COMMENT ON COLUMN wms_inbound_item.created_by IS '创建人ID';
COMMENT ON COLUMN wms_inbound_item.updated_at IS '更新时间';
COMMENT ON COLUMN wms_inbound_item.updated_by IS '更新人ID';
COMMENT ON COLUMN wms_inbound_item.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN wms_inbound_item.version IS '乐观锁版本号';
