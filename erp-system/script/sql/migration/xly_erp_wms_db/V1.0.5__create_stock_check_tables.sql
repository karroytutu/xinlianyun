-- =============================================
-- 鑫链云ERP系统 - 仓储物流库
-- 数据库: xly_erp_wms_db
-- 版本: V1.0.5
-- 说明: 创建盘点单表 wms_stock_check 和盘点明细表 wms_stock_check_item
-- =============================================

-- 设置search_path
SET search_path TO public;

-- =============================================
-- 创建盘点单表 wms_stock_check
-- =============================================
CREATE TABLE IF NOT EXISTS wms_stock_check (
    id BIGINT NOT NULL DEFAULT next_id(),
    check_no VARCHAR(30) NOT NULL,
    warehouse_id BIGINT NOT NULL,
    warehouse_name VARCHAR(100) DEFAULT NULL,
    check_type SMALLINT NOT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    total_sku_count INT NOT NULL DEFAULT 0,
    checked_sku_count INT NOT NULL DEFAULT 0,
    diff_count INT NOT NULL DEFAULT 0,
    total_book_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    total_actual_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    total_diff_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    started_at TIMESTAMP DEFAULT NULL,
    completed_at TIMESTAMP DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_wms_stock_check PRIMARY KEY (id),
    CONSTRAINT uk_wms_stock_check_no UNIQUE (check_no),
    CONSTRAINT chk_stock_check_type CHECK (check_type IN (1, 2, 3)),
    CONSTRAINT chk_stock_check_status CHECK (status IN (1, 2, 3, 4, 5))
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_stock_check_warehouse_id ON wms_stock_check (warehouse_id);
CREATE INDEX IF NOT EXISTS idx_wms_stock_check_status ON wms_stock_check (status);

-- 添加表注释
COMMENT ON TABLE wms_stock_check IS '库存盘点表';

-- 添加字段注释
COMMENT ON COLUMN wms_stock_check.id IS '主键ID';
COMMENT ON COLUMN wms_stock_check.check_no IS '盘点单号，格式CK202603300001';
COMMENT ON COLUMN wms_stock_check.warehouse_id IS '仓库ID';
COMMENT ON COLUMN wms_stock_check.warehouse_name IS '仓库名称（冗余字段）';
COMMENT ON COLUMN wms_stock_check.check_type IS '盘点类型：1-全盘 2-抽盘 3-循环盘';
COMMENT ON COLUMN wms_stock_check.status IS '状态：1-待盘点 2-盘点中 3-待审核 4-已完成 5-已取消';
COMMENT ON COLUMN wms_stock_check.total_sku_count IS '盘点SKU总数';
COMMENT ON COLUMN wms_stock_check.checked_sku_count IS '已盘点SKU数';
COMMENT ON COLUMN wms_stock_check.diff_count IS '差异SKU数';
COMMENT ON COLUMN wms_stock_check.total_book_qty IS '账面总数量';
COMMENT ON COLUMN wms_stock_check.total_actual_qty IS '实盘总数量';
COMMENT ON COLUMN wms_stock_check.total_diff_qty IS '差异总数量';
COMMENT ON COLUMN wms_stock_check.started_at IS '开始盘点时间';
COMMENT ON COLUMN wms_stock_check.completed_at IS '完成时间';
COMMENT ON COLUMN wms_stock_check.remark IS '备注';
COMMENT ON COLUMN wms_stock_check.created_at IS '创建时间';
COMMENT ON COLUMN wms_stock_check.created_by IS '创建人ID';
COMMENT ON COLUMN wms_stock_check.updated_at IS '更新时间';
COMMENT ON COLUMN wms_stock_check.updated_by IS '更新人ID';
COMMENT ON COLUMN wms_stock_check.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN wms_stock_check.version IS '乐观锁版本号';

-- =============================================
-- 创建盘点明细表 wms_stock_check_item
-- =============================================
CREATE TABLE IF NOT EXISTS wms_stock_check_item (
    id BIGINT NOT NULL DEFAULT next_id(),
    check_id BIGINT NOT NULL,
    check_no VARCHAR(30) NOT NULL,
    sku_id BIGINT NOT NULL,
    sku_code VARCHAR(50) DEFAULT NULL,
    sku_name VARCHAR(200) DEFAULT NULL,
    batch_no VARCHAR(30) DEFAULT NULL,
    book_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    actual_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    diff_qty DECIMAL(18,4) NOT NULL DEFAULT 0,
    diff_type SMALLINT NOT NULL DEFAULT 0,
    location_code VARCHAR(50) DEFAULT NULL,
    is_checked SMALLINT NOT NULL DEFAULT 0,
    checked_at TIMESTAMP DEFAULT NULL,
    checked_by BIGINT DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_wms_stock_check_item PRIMARY KEY (id),
    CONSTRAINT fk_stock_check_item_check FOREIGN KEY (check_id) REFERENCES wms_stock_check(id) ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_wms_stock_check_item_check_id ON wms_stock_check_item (check_id);
CREATE INDEX IF NOT EXISTS idx_wms_stock_check_item_sku_id ON wms_stock_check_item (sku_id);

-- 添加表注释
COMMENT ON TABLE wms_stock_check_item IS '库存盘点明细表';

-- 添加字段注释
COMMENT ON COLUMN wms_stock_check_item.id IS '主键ID';
COMMENT ON COLUMN wms_stock_check_item.check_id IS '盘点单ID，关联wms_stock_check';
COMMENT ON COLUMN wms_stock_check_item.check_no IS '盘点单号（冗余字段）';
COMMENT ON COLUMN wms_stock_check_item.sku_id IS 'SKU ID';
COMMENT ON COLUMN wms_stock_check_item.sku_code IS 'SKU编码（冗余字段）';
COMMENT ON COLUMN wms_stock_check_item.sku_name IS 'SKU名称（冗余字段）';
COMMENT ON COLUMN wms_stock_check_item.batch_no IS '批次号';
COMMENT ON COLUMN wms_stock_check_item.book_qty IS '账面数量';
COMMENT ON COLUMN wms_stock_check_item.actual_qty IS '实盘数量';
COMMENT ON COLUMN wms_stock_check_item.diff_qty IS '差异数量（actual_qty - book_qty）';
COMMENT ON COLUMN wms_stock_check_item.diff_type IS '差异类型：0-无差异 1-盘盈 2-盘亏';
COMMENT ON COLUMN wms_stock_check_item.location_code IS '盘点库位';
COMMENT ON COLUMN wms_stock_check_item.is_checked IS '是否已盘点：0-否 1-是';
COMMENT ON COLUMN wms_stock_check_item.checked_at IS '盘点时间';
COMMENT ON COLUMN wms_stock_check_item.checked_by IS '盘点人ID';
COMMENT ON COLUMN wms_stock_check_item.remark IS '备注';
COMMENT ON COLUMN wms_stock_check_item.created_at IS '创建时间';
COMMENT ON COLUMN wms_stock_check_item.created_by IS '创建人ID';
COMMENT ON COLUMN wms_stock_check_item.updated_at IS '更新时间';
COMMENT ON COLUMN wms_stock_check_item.updated_by IS '更新人ID';
COMMENT ON COLUMN wms_stock_check_item.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN wms_stock_check_item.version IS '乐观锁版本号';
