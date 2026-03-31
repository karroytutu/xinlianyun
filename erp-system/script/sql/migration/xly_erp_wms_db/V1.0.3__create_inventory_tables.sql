-- =============================================
-- 鑫链云ERP系统 - 仓储物流库
-- 数据库: xly_erp_wms_db
-- 版本: V1.0.3
-- 说明: 创建库存表、库存预留表、库存预留明细表、库存变动日志表
-- =============================================

-- 设置search_path
SET search_path TO public;

-- =============================================
-- 创建库存表 wms_inventory
-- =============================================
CREATE TABLE IF NOT EXISTS wms_inventory (
    id BIGINT NOT NULL DEFAULT next_id(),
    warehouse_id BIGINT NOT NULL,
    warehouse_name VARCHAR(100) DEFAULT NULL,
    sku_id BIGINT NOT NULL,
    sku_code VARCHAR(50) DEFAULT NULL,
    sku_name VARCHAR(200) DEFAULT NULL,
    batch_no VARCHAR(30) DEFAULT NULL,
    actual_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    reserved_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    frozen_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    available_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    in_transit_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    min_stock DECIMAL(18,4) NOT NULL DEFAULT 0,
    max_stock DECIMAL(18,4) NOT NULL DEFAULT 0,
    cost_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    production_date DATE DEFAULT NULL,
    expiry_date DATE DEFAULT NULL,
    location_code VARCHAR(50) DEFAULT NULL,
    last_inbound_at TIMESTAMP DEFAULT NULL,
    last_outbound_at TIMESTAMP DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_wms_inventory PRIMARY KEY (id),
    CONSTRAINT uk_wms_inventory_warehouse_sku_batch UNIQUE (warehouse_id, sku_id, batch_no),
    CONSTRAINT chk_inventory_qty_non_negative CHECK (
        actual_qty >= 0 AND
        reserved_qty >= 0 AND
        frozen_qty >= 0 AND
        available_qty >= 0 AND
        in_transit_qty >= 0
    )
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_inventory_warehouse_id ON wms_inventory (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_wms_inventory_sku_id ON wms_inventory (sku_id);
CREATE INDEX IF NOT EXISTS idx_wms_inventory_batch_no ON wms_inventory (batch_no);

-- 添加表注释
COMMENT ON TABLE wms_inventory IS '库存表';

-- 添加字段注释
COMMENT ON COLUMN wms_inventory.id IS '主键ID';
COMMENT ON COLUMN wms_inventory.warehouse_id IS '仓库ID，关联mst_warehouse';
COMMENT ON COLUMN wms_inventory.warehouse_name IS '仓库名称（冗余字段）';
COMMENT ON COLUMN wms_inventory.sku_id IS 'SKU ID，关联mst_product_sku';
COMMENT ON COLUMN wms_inventory.sku_code IS 'SKU编码（冗余字段）';
COMMENT ON COLUMN wms_inventory.sku_name IS 'SKU名称（冗余字段）';
COMMENT ON COLUMN wms_inventory.batch_no IS '批次号';
COMMENT ON COLUMN wms_inventory.actual_qty IS '实际库存（物理库存）';
COMMENT ON COLUMN wms_inventory.reserved_qty IS '预留库存（已确认订单占用）';
COMMENT ON COLUMN wms_inventory.frozen_qty IS '冻结库存（盘点中等）';
COMMENT ON COLUMN wms_inventory.available_qty IS '可用库存（actual_qty - reserved_qty - frozen_qty）';
COMMENT ON COLUMN wms_inventory.in_transit_qty IS '在途库存（调拨中）';
COMMENT ON COLUMN wms_inventory.min_stock IS '安全库存（预警下限）';
COMMENT ON COLUMN wms_inventory.max_stock IS '最大库存（预警上限）';
COMMENT ON COLUMN wms_inventory.cost_price IS '成本价';
COMMENT ON COLUMN wms_inventory.production_date IS '生产日期';
COMMENT ON COLUMN wms_inventory.expiry_date IS '有效期至';
COMMENT ON COLUMN wms_inventory.location_code IS '默认库位编码';
COMMENT ON COLUMN wms_inventory.last_inbound_at IS '最后入库时间';
COMMENT ON COLUMN wms_inventory.last_outbound_at IS '最后出库时间';
COMMENT ON COLUMN wms_inventory.created_at IS '创建时间';
COMMENT ON COLUMN wms_inventory.created_by IS '创建人ID';
COMMENT ON COLUMN wms_inventory.updated_at IS '更新时间';
COMMENT ON COLUMN wms_inventory.updated_by IS '更新人ID';
COMMENT ON COLUMN wms_inventory.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN wms_inventory.version IS '乐观锁版本号';

-- =============================================
-- 创建库存预留表 wms_inventory_reserve
-- =============================================
CREATE TABLE IF NOT EXISTS wms_inventory_reserve (
    id BIGINT NOT NULL DEFAULT next_id(),
    reserve_no VARCHAR(30) NOT NULL,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(30) NOT NULL,
    warehouse_id BIGINT NOT NULL,
    warehouse_name VARCHAR(100) DEFAULT NULL,
    reserve_type SMALLINT NOT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    total_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    deducted_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    released_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    expire_at TIMESTAMP DEFAULT NULL,
    reserved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deducted_at TIMESTAMP DEFAULT NULL,
    released_at TIMESTAMP DEFAULT NULL,
    release_reason VARCHAR(200) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_wms_inventory_reserve PRIMARY KEY (id),
    CONSTRAINT uk_wms_inventory_reserve_no UNIQUE (reserve_no),
    CONSTRAINT uk_wms_inventory_reserve_order_id UNIQUE (order_id),
    CONSTRAINT chk_reserve_type CHECK (reserve_type IN (1, 2, 3)),
    CONSTRAINT chk_reserve_status CHECK (status IN (1, 2, 3, 4))
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_inventory_reserve_warehouse_id ON wms_inventory_reserve (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_wms_inventory_reserve_status ON wms_inventory_reserve (status);

-- 添加表注释
COMMENT ON TABLE wms_inventory_reserve IS '库存预留表';

-- 添加字段注释
COMMENT ON COLUMN wms_inventory_reserve.id IS '主键ID';
COMMENT ON COLUMN wms_inventory_reserve.reserve_no IS '预留单号，格式RS202603300001';
COMMENT ON COLUMN wms_inventory_reserve.order_id IS '订单ID，关联ord_sales_order';
COMMENT ON COLUMN wms_inventory_reserve.order_no IS '订单编号';
COMMENT ON COLUMN wms_inventory_reserve.warehouse_id IS '仓库ID';
COMMENT ON COLUMN wms_inventory_reserve.warehouse_name IS '仓库名称（冗余字段）';
COMMENT ON COLUMN wms_inventory_reserve.reserve_type IS '预留类型：1-订单预留 2-调拨预留 3-其他';
COMMENT ON COLUMN wms_inventory_reserve.status IS '状态：1-已预留 2-已扣减 3-已释放 4-已过期';
COMMENT ON COLUMN wms_inventory_reserve.total_qty IS '预留总数量';
COMMENT ON COLUMN wms_inventory_reserve.deducted_qty IS '已扣减数量';
COMMENT ON COLUMN wms_inventory_reserve.released_qty IS '已释放数量';
COMMENT ON COLUMN wms_inventory_reserve.expire_at IS '过期时间';
COMMENT ON COLUMN wms_inventory_reserve.reserved_at IS '预留时间';
COMMENT ON COLUMN wms_inventory_reserve.deducted_at IS '扣减时间';
COMMENT ON COLUMN wms_inventory_reserve.released_at IS '释放时间';
COMMENT ON COLUMN wms_inventory_reserve.release_reason IS '释放原因';
COMMENT ON COLUMN wms_inventory_reserve.remark IS '备注';
COMMENT ON COLUMN wms_inventory_reserve.created_at IS '创建时间';
COMMENT ON COLUMN wms_inventory_reserve.created_by IS '创建人ID';
COMMENT ON COLUMN wms_inventory_reserve.updated_at IS '更新时间';
COMMENT ON COLUMN wms_inventory_reserve.updated_by IS '更新人ID';
COMMENT ON COLUMN wms_inventory_reserve.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN wms_inventory_reserve.version IS '乐观锁版本号';

-- =============================================
-- 创建库存预留明细表 wms_inventory_reserve_item
-- =============================================
CREATE TABLE IF NOT EXISTS wms_inventory_reserve_item (
    id BIGINT NOT NULL DEFAULT next_id(),
    reserve_id BIGINT NOT NULL,
    reserve_no VARCHAR(30) NOT NULL,
    sku_id BIGINT NOT NULL,
    sku_code VARCHAR(50) DEFAULT NULL,
    sku_name VARCHAR(200) DEFAULT NULL,
    reserved_qty DECIMAL(18,4) NOT NULL,
    deducted_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    released_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    batch_no VARCHAR(30) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_wms_inventory_reserve_item PRIMARY KEY (id),
    CONSTRAINT fk_reserve_item_reserve FOREIGN KEY (reserve_id) REFERENCES wms_inventory_reserve(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_inventory_reserve_item_reserve_id ON wms_inventory_reserve_item (reserve_id);
CREATE INDEX IF NOT EXISTS idx_wms_inventory_reserve_item_sku_id ON wms_inventory_reserve_item (sku_id);

-- 添加表注释
COMMENT ON TABLE wms_inventory_reserve_item IS '库存预留明细表';

-- 添加字段注释
COMMENT ON COLUMN wms_inventory_reserve_item.id IS '主键ID';
COMMENT ON COLUMN wms_inventory_reserve_item.reserve_id IS '预留ID，关联wms_inventory_reserve';
COMMENT ON COLUMN wms_inventory_reserve_item.reserve_no IS '预留单号（冗余字段）';
COMMENT ON COLUMN wms_inventory_reserve_item.sku_id IS 'SKU ID';
COMMENT ON COLUMN wms_inventory_reserve_item.sku_code IS 'SKU编码（冗余字段）';
COMMENT ON COLUMN wms_inventory_reserve_item.sku_name IS 'SKU名称（冗余字段）';
COMMENT ON COLUMN wms_inventory_reserve_item.reserved_qty IS '预留数量';
COMMENT ON COLUMN wms_inventory_reserve_item.deducted_qty IS '已扣减数量';
COMMENT ON COLUMN wms_inventory_reserve_item.released_qty IS '已释放数量';
COMMENT ON COLUMN wms_inventory_reserve_item.batch_no IS '批次号（预留时分配）';
COMMENT ON COLUMN wms_inventory_reserve_item.created_at IS '创建时间';
COMMENT ON COLUMN wms_inventory_reserve_item.created_by IS '创建人ID';
COMMENT ON COLUMN wms_inventory_reserve_item.updated_at IS '更新时间';
COMMENT ON COLUMN wms_inventory_reserve_item.updated_by IS '更新人ID';
COMMENT ON COLUMN wms_inventory_reserve_item.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN wms_inventory_reserve_item.version IS '乐观锁版本号';

-- =============================================
-- 创建库存变动日志表 wms_inventory_log
-- 说明: 此表只有id/created_at/created_by，不需要全部公共字段
-- =============================================
CREATE TABLE IF NOT EXISTS wms_inventory_log (
    id BIGINT NOT NULL DEFAULT next_id(),
    warehouse_id BIGINT NOT NULL,
    sku_id BIGINT NOT NULL,
    batch_no VARCHAR(30) DEFAULT NULL,
    change_type SMALLINT NOT NULL,
    change_qty DECIMAL(18,4) NOT NULL,
    before_qty DECIMAL(18,4) NOT NULL,
    after_qty DECIMAL(18,4) NOT NULL,
    source_type VARCHAR(50) DEFAULT NULL,
    source_id BIGINT DEFAULT NULL,
    source_no VARCHAR(30) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    CONSTRAINT pk_wms_inventory_log PRIMARY KEY (id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_inventory_log_warehouse_sku ON wms_inventory_log (warehouse_id, sku_id);
CREATE INDEX IF NOT EXISTS idx_wms_inventory_log_source ON wms_inventory_log (source_type, source_id);
CREATE INDEX IF NOT EXISTS idx_wms_inventory_log_created_at ON wms_inventory_log (created_at);

-- 添加表注释
COMMENT ON TABLE wms_inventory_log IS '库存变动日志表';

-- 添加字段注释
COMMENT ON COLUMN wms_inventory_log.id IS '主键ID';
COMMENT ON COLUMN wms_inventory_log.warehouse_id IS '仓库ID';
COMMENT ON COLUMN wms_inventory_log.sku_id IS 'SKU ID';
COMMENT ON COLUMN wms_inventory_log.batch_no IS '批次号';
COMMENT ON COLUMN wms_inventory_log.change_type IS '变动类型：1-入库 2-出库 3-预留 4-释放 5-冻结 6-解冻 7-调整 8-盘点';
COMMENT ON COLUMN wms_inventory_log.change_qty IS '变动数量（正数为增加，负数为减少）';
COMMENT ON COLUMN wms_inventory_log.before_qty IS '变动前数量';
COMMENT ON COLUMN wms_inventory_log.after_qty IS '变动后数量';
COMMENT ON COLUMN wms_inventory_log.source_type IS '来源类型（INBOUND/OUTBOUND/ORDER等）';
COMMENT ON COLUMN wms_inventory_log.source_id IS '来源单据ID';
COMMENT ON COLUMN wms_inventory_log.source_no IS '来源单据编号';
COMMENT ON COLUMN wms_inventory_log.remark IS '备注';
COMMENT ON COLUMN wms_inventory_log.created_at IS '创建时间';
COMMENT ON COLUMN wms_inventory_log.created_by IS '创建人ID';
