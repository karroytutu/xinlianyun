-- =============================================
-- 鑫链云ERP系统 - 财务服务
-- 数据库: xly_erp_finance_db
-- 版本: V1.0.5
-- 说明: 创建付款单表 fin_payment
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建付款单表
CREATE TABLE IF NOT EXISTS fin_payment (
    id BIGINT NOT NULL DEFAULT next_id(),
    payment_no VARCHAR(30) NOT NULL,
    supplier_id BIGINT NOT NULL,
    supplier_name VARCHAR(200) DEFAULT NULL,
    payment_type SMALLINT NOT NULL,
    payment_method SMALLINT NOT NULL,
    account_id BIGINT NOT NULL,
    account_name VARCHAR(100) DEFAULT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    settled_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    unsettled_amount DECIMAL(18,2) NOT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    payment_date DATE NOT NULL,
    voucher_id BIGINT DEFAULT NULL,
    voucher_no VARCHAR(30) DEFAULT NULL,
    submitted_at TIMESTAMP DEFAULT NULL,
    approved_at TIMESTAMP DEFAULT NULL,
    approved_by BIGINT DEFAULT NULL,
    paid_at TIMESTAMP DEFAULT NULL,
    settled_at TIMESTAMP DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_payment PRIMARY KEY (id),
    CONSTRAINT uk_fin_payment_no UNIQUE (payment_no)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_fin_payment_supplier_id ON fin_payment (supplier_id);
CREATE INDEX IF NOT EXISTS idx_fin_payment_account_id ON fin_payment (account_id);
CREATE INDEX IF NOT EXISTS idx_fin_payment_status ON fin_payment (status);
CREATE INDEX IF NOT EXISTS idx_fin_payment_payment_date ON fin_payment (payment_date);

-- 添加表注释
COMMENT ON TABLE fin_payment IS '付款单表';

-- 添加字段注释
COMMENT ON COLUMN fin_payment.id IS '主键ID';
COMMENT ON COLUMN fin_payment.payment_no IS '付款单号';
COMMENT ON COLUMN fin_payment.supplier_id IS '供应商ID';
COMMENT ON COLUMN fin_payment.supplier_name IS '供应商名称';
COMMENT ON COLUMN fin_payment.payment_type IS '付款类型：1-正常付款 2-预付款 3-保证金';
COMMENT ON COLUMN fin_payment.payment_method IS '付款方式：1-现金 2-银行转账 3-支票';
COMMENT ON COLUMN fin_payment.account_id IS '账户ID';
COMMENT ON COLUMN fin_payment.account_name IS '账户名称';
COMMENT ON COLUMN fin_payment.total_amount IS '总金额';
COMMENT ON COLUMN fin_payment.settled_amount IS '已核销金额';
COMMENT ON COLUMN fin_payment.unsettled_amount IS '未核销金额';
COMMENT ON COLUMN fin_payment.status IS '状态：1-草稿 2-待审批 3-已审批 4-已付款 5-已核销 6-已取消';
COMMENT ON COLUMN fin_payment.payment_date IS '付款日期';
COMMENT ON COLUMN fin_payment.voucher_id IS '凭证ID';
COMMENT ON COLUMN fin_payment.voucher_no IS '凭证编号';
COMMENT ON COLUMN fin_payment.submitted_at IS '提交时间';
COMMENT ON COLUMN fin_payment.approved_at IS '审批时间';
COMMENT ON COLUMN fin_payment.approved_by IS '审批人ID';
COMMENT ON COLUMN fin_payment.paid_at IS '付款时间';
COMMENT ON COLUMN fin_payment.settled_at IS '核销时间';
COMMENT ON COLUMN fin_payment.remark IS '备注';
COMMENT ON COLUMN fin_payment.created_at IS '创建时间';
COMMENT ON COLUMN fin_payment.created_by IS '创建人ID';
COMMENT ON COLUMN fin_payment.updated_at IS '更新时间';
COMMENT ON COLUMN fin_payment.updated_by IS '更新人ID';
COMMENT ON COLUMN fin_payment.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN fin_payment.version IS '乐观锁版本号';
