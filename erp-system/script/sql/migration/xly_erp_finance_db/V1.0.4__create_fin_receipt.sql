-- =============================================
-- 鑫链云ERP系统 - 财务服务
-- 数据库: xly_erp_finance_db
-- 版本: V1.0.4
-- 说明: 创建收款单表 fin_receipt
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建收款单表
CREATE TABLE IF NOT EXISTS fin_receipt (
    id BIGINT NOT NULL DEFAULT next_id(),
    receipt_no VARCHAR(30) NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200) DEFAULT NULL,
    receipt_type SMALLINT NOT NULL,
    receipt_method SMALLINT NOT NULL,
    account_id BIGINT NOT NULL,
    account_name VARCHAR(100) DEFAULT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    settled_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    unsettled_amount DECIMAL(18,2) NOT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    receipt_date DATE NOT NULL,
    voucher_id BIGINT DEFAULT NULL,
    voucher_no VARCHAR(30) DEFAULT NULL,
    approved_at TIMESTAMP DEFAULT NULL,
    approved_by BIGINT DEFAULT NULL,
    settled_at TIMESTAMP DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_receipt PRIMARY KEY (id),
    CONSTRAINT uk_fin_receipt_no UNIQUE (receipt_no)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_fin_receipt_customer_id ON fin_receipt (customer_id);
CREATE INDEX IF NOT EXISTS idx_fin_receipt_account_id ON fin_receipt (account_id);
CREATE INDEX IF NOT EXISTS idx_fin_receipt_status ON fin_receipt (status);
CREATE INDEX IF NOT EXISTS idx_fin_receipt_receipt_date ON fin_receipt (receipt_date);

-- 添加表注释
COMMENT ON TABLE fin_receipt IS '收款单表';

-- 添加字段注释
COMMENT ON COLUMN fin_receipt.id IS '主键ID';
COMMENT ON COLUMN fin_receipt.receipt_no IS '收款单号';
COMMENT ON COLUMN fin_receipt.customer_id IS '客户ID';
COMMENT ON COLUMN fin_receipt.customer_name IS '客户名称';
COMMENT ON COLUMN fin_receipt.receipt_type IS '收款类型：1-正常收款 2-预收款 3-保证金';
COMMENT ON COLUMN fin_receipt.receipt_method IS '收款方式：1-现金 2-银行转账 3-微信支付 4-支付宝 5-支票';
COMMENT ON COLUMN fin_receipt.account_id IS '账户ID';
COMMENT ON COLUMN fin_receipt.account_name IS '账户名称';
COMMENT ON COLUMN fin_receipt.total_amount IS '总金额';
COMMENT ON COLUMN fin_receipt.settled_amount IS '已核销金额';
COMMENT ON COLUMN fin_receipt.unsettled_amount IS '未核销金额';
COMMENT ON COLUMN fin_receipt.status IS '状态：1-待审核 2-已审核 3-已核销 4-已取消';
COMMENT ON COLUMN fin_receipt.receipt_date IS '收款日期';
COMMENT ON COLUMN fin_receipt.voucher_id IS '凭证ID';
COMMENT ON COLUMN fin_receipt.voucher_no IS '凭证编号';
COMMENT ON COLUMN fin_receipt.approved_at IS '审核时间';
COMMENT ON COLUMN fin_receipt.approved_by IS '审核人ID';
COMMENT ON COLUMN fin_receipt.settled_at IS '核销时间';
COMMENT ON COLUMN fin_receipt.remark IS '备注';
COMMENT ON COLUMN fin_receipt.created_at IS '创建时间';
COMMENT ON COLUMN fin_receipt.created_by IS '创建人ID';
COMMENT ON COLUMN fin_receipt.updated_at IS '更新时间';
COMMENT ON COLUMN fin_receipt.updated_by IS '更新人ID';
COMMENT ON COLUMN fin_receipt.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN fin_receipt.version IS '乐观锁版本号';
