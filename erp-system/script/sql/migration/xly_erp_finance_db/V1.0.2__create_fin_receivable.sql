-- =============================================
-- 鑫链云ERP系统 - 财务服务
-- 数据库: xly_erp_finance_db
-- 版本: V1.0.2
-- 说明: 创建应收账款表 fin_receivable
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建应收账款表
CREATE TABLE IF NOT EXISTS fin_receivable (
    id BIGINT NOT NULL DEFAULT next_id(),
    receivable_no VARCHAR(30) NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200) DEFAULT NULL,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(30) NOT NULL,
    outbound_id BIGINT DEFAULT NULL,
    outbound_no VARCHAR(30) DEFAULT NULL,
    receivable_type SMALLINT NOT NULL,
    original_amount DECIMAL(18,2) NOT NULL,
    received_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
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
    CONSTRAINT pk_fin_receivable PRIMARY KEY (id),
    CONSTRAINT uk_fin_receivable_no UNIQUE (receivable_no)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_fin_receivable_customer_id ON fin_receivable (customer_id);
CREATE INDEX IF NOT EXISTS idx_fin_receivable_order_id ON fin_receivable (order_id);
CREATE INDEX IF NOT EXISTS idx_fin_receivable_status ON fin_receivable (status);
CREATE INDEX IF NOT EXISTS idx_fin_receivable_due_date ON fin_receivable (due_date);
CREATE INDEX IF NOT EXISTS idx_fin_receivable_billing_date ON fin_receivable (billing_date);

-- 添加表注释
COMMENT ON TABLE fin_receivable IS '应收账款表';

-- 添加字段注释
COMMENT ON COLUMN fin_receivable.id IS '主键ID';
COMMENT ON COLUMN fin_receivable.receivable_no IS '应收编号';
COMMENT ON COLUMN fin_receivable.customer_id IS '客户ID';
COMMENT ON COLUMN fin_receivable.customer_name IS '客户名称';
COMMENT ON COLUMN fin_receivable.order_id IS '来源订单ID';
COMMENT ON COLUMN fin_receivable.order_no IS '来源订单编号';
COMMENT ON COLUMN fin_receivable.outbound_id IS '出库单ID';
COMMENT ON COLUMN fin_receivable.outbound_no IS '出库单编号';
COMMENT ON COLUMN fin_receivable.receivable_type IS '应收类型：1-销售应收 2-退货冲抵 3-其他应收';
COMMENT ON COLUMN fin_receivable.original_amount IS '原始金额';
COMMENT ON COLUMN fin_receivable.received_amount IS '已收金额';
COMMENT ON COLUMN fin_receivable.remaining_amount IS '剩余金额';
COMMENT ON COLUMN fin_receivable.discount_amount IS '优惠/减免金额';
COMMENT ON COLUMN fin_receivable.status IS '状态：1-待收款 2-部分收款 3-已完成 4-已逾期 5-已核销';
COMMENT ON COLUMN fin_receivable.billing_date IS '开票日期';
COMMENT ON COLUMN fin_receivable.due_date IS '到期日期';
COMMENT ON COLUMN fin_receivable.overdue_days IS '逾期天数';
COMMENT ON COLUMN fin_receivable.settled_at IS '结清时间';
COMMENT ON COLUMN fin_receivable.remark IS '备注';
COMMENT ON COLUMN fin_receivable.created_at IS '创建时间';
COMMENT ON COLUMN fin_receivable.created_by IS '创建人ID';
COMMENT ON COLUMN fin_receivable.updated_at IS '更新时间';
COMMENT ON COLUMN fin_receivable.updated_by IS '更新人ID';
COMMENT ON COLUMN fin_receivable.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN fin_receivable.version IS '乐观锁版本号';
