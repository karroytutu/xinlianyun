-- =============================================
-- 鑫链云ERP系统 - 财务服务
-- 数据库: xly_erp_finance_db
-- 版本: V1.0.7
-- 说明: 创建凭证分录表 fin_voucher_entry
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建凭证分录表
CREATE TABLE IF NOT EXISTS fin_voucher_entry (
    id BIGINT NOT NULL DEFAULT next_id(),
    voucher_id BIGINT NOT NULL,
    voucher_no VARCHAR(30) NOT NULL,
    entry_no INT NOT NULL,
    account_code VARCHAR(30) NOT NULL,
    account_name VARCHAR(100) NOT NULL,
    debit_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    credit_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    exchange_rate DECIMAL(18,6) NOT NULL DEFAULT 1,
    original_amount DECIMAL(18,2) DEFAULT NULL,
    customer_id BIGINT DEFAULT NULL,
    supplier_id BIGINT DEFAULT NULL,
    description VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_voucher_entry PRIMARY KEY (id),
    CONSTRAINT fk_fin_voucher_entry_voucher FOREIGN KEY (voucher_id) REFERENCES fin_voucher (id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_fin_voucher_entry_voucher_id ON fin_voucher_entry (voucher_id);
CREATE INDEX IF NOT EXISTS idx_fin_voucher_entry_account_code ON fin_voucher_entry (account_code);
CREATE INDEX IF NOT EXISTS idx_fin_voucher_entry_customer_id ON fin_voucher_entry (customer_id);
CREATE INDEX IF NOT EXISTS idx_fin_voucher_entry_supplier_id ON fin_voucher_entry (supplier_id);

-- 添加表注释
COMMENT ON TABLE fin_voucher_entry IS '凭证分录表';

-- 添加字段注释
COMMENT ON COLUMN fin_voucher_entry.id IS '主键ID';
COMMENT ON COLUMN fin_voucher_entry.voucher_id IS '凭证ID';
COMMENT ON COLUMN fin_voucher_entry.voucher_no IS '凭证编号';
COMMENT ON COLUMN fin_voucher_entry.entry_no IS '分录序号';
COMMENT ON COLUMN fin_voucher_entry.account_code IS '科目编码';
COMMENT ON COLUMN fin_voucher_entry.account_name IS '科目名称';
COMMENT ON COLUMN fin_voucher_entry.debit_amount IS '借方金额';
COMMENT ON COLUMN fin_voucher_entry.credit_amount IS '贷方金额';
COMMENT ON COLUMN fin_voucher_entry.currency IS '币种';
COMMENT ON COLUMN fin_voucher_entry.exchange_rate IS '汇率';
COMMENT ON COLUMN fin_voucher_entry.original_amount IS '原币金额';
COMMENT ON COLUMN fin_voucher_entry.customer_id IS '客户ID';
COMMENT ON COLUMN fin_voucher_entry.supplier_id IS '供应商ID';
COMMENT ON COLUMN fin_voucher_entry.description IS '摘要';
COMMENT ON COLUMN fin_voucher_entry.created_at IS '创建时间';
COMMENT ON COLUMN fin_voucher_entry.created_by IS '创建人ID';
COMMENT ON COLUMN fin_voucher_entry.updated_at IS '更新时间';
COMMENT ON COLUMN fin_voucher_entry.updated_by IS '更新人ID';
COMMENT ON COLUMN fin_voucher_entry.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN fin_voucher_entry.version IS '乐观锁版本号';
