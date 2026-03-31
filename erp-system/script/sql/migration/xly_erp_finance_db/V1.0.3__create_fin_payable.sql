-- =============================================
-- 鑫链云ERP系统 - 财务服务
-- 数据库: xly_erp_finance_db
-- 版本: V1.0.3
-- 说明: 创建应付账款表 fin_payable
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建应付账款表
CREATE TABLE IF NOT EXISTS fin_payable (
    id BIGINT NOT NULL DEFAULT next_id(),
    payable_no VARCHAR(30) NOT NULL,
    supplier_id BIGINT NOT NULL,
    supplier_name VARCHAR(200) DEFAULT NULL,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(30) NOT NULL,
    inbound_id BIGINT DEFAULT NULL,
    inbound_no VARCHAR(30) DEFAULT NULL,
    payable_type SMALLINT NOT NULL,
    original_amount DECIMAL(18,2) NOT NULL,
    paid_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    remaining_amount DECIMAL(18,2) NOT NULL,
    discount_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    billing_date DATE NOT NULL,
    due_date DATE NOT NULL,
    overdue_days INT NOT NULL DEFAULT 0,
    settled_at TIMESTAMP DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_payable PRIMARY KEY (id),
    CONSTRAINT uk_fin_payable_no UNIQUE (payable_no)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_fin_payable_supplier_id ON fin_payable (supplier_id);
CREATE INDEX IF NOT EXISTS idx_fin_payable_order_id ON fin_payable (order_id);
CREATE INDEX IF NOT EXISTS idx_fin_payable_status ON fin_payable (status);
CREATE INDEX IF NOT EXISTS idx_fin_payable_due_date ON fin_payable (due_date);

-- 添加表注释
COMMENT ON TABLE fin_payable IS '应付账款表';

-- 添加字段注释
COMMENT ON COLUMN fin_payable.id IS '主键ID';
COMMENT ON COLUMN fin_payable.payable_no IS '应付编号';
COMMENT ON COLUMN fin_payable.supplier_id IS '供应商ID';
COMMENT ON COLUMN fin_payable.supplier_name IS '供应商名称';
COMMENT ON COLUMN fin_payable.order_id IS '来源采购订单ID';
COMMENT ON COLUMN fin_payable.order_no IS '来源订单编号';
COMMENT ON COLUMN fin_payable.inbound_id IS '入库单ID';
COMMENT ON COLUMN fin_payable.inbound_no IS '入库单编号';
COMMENT ON COLUMN fin_payable.payable_type IS '应付类型：1-采购应付 2-退货冲抵 3-其他应付';
COMMENT ON COLUMN fin_payable.original_amount IS '原始金额';
COMMENT ON COLUMN fin_payable.paid_amount IS '已付金额';
COMMENT ON COLUMN fin_payable.remaining_amount IS '剩余金额';
COMMENT ON COLUMN fin_payable.discount_amount IS '优惠/减免金额';
COMMENT ON COLUMN fin_payable.status IS '状态：1-待付款 2-部分付款 3-已完成 4-已逾期 5-已核销';
COMMENT ON COLUMN fin_payable.billing_date IS '入账日期';
COMMENT ON COLUMN fin_payable.due_date IS '到期日期';
COMMENT ON COLUMN fin_payable.overdue_days IS '逾期天数';
COMMENT ON COLUMN fin_payable.settled_at IS '结清时间';
COMMENT ON COLUMN fin_payable.remark IS '备注';
COMMENT ON COLUMN fin_payable.created_at IS '创建时间';
COMMENT ON COLUMN fin_payable.created_by IS '创建人ID';
COMMENT ON COLUMN fin_payable.updated_at IS '更新时间';
COMMENT ON COLUMN fin_payable.updated_by IS '更新人ID';
COMMENT ON COLUMN fin_payable.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN fin_payable.version IS '乐观锁版本号';
