-- =============================================
-- 鑫链云ERP系统 - 财务服务
-- 数据库: xly_erp_finance_db
-- 版本: V1.0.6
-- 说明: 创建会计凭证表 fin_voucher
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建会计凭证表
CREATE TABLE IF NOT EXISTS fin_voucher (
    id BIGINT NOT NULL DEFAULT next_id(),
    voucher_no VARCHAR(30) NOT NULL,
    voucher_type SMALLINT NOT NULL,
    voucher_date DATE NOT NULL,
    accounting_period VARCHAR(20) NOT NULL,
    source_type VARCHAR(50) DEFAULT NULL,
    source_id BIGINT DEFAULT NULL,
    source_no VARCHAR(30) DEFAULT NULL,
    total_debit DECIMAL(18,2) NOT NULL DEFAULT 0,
    total_credit DECIMAL(18,2) NOT NULL DEFAULT 0,
    entry_count INT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    description VARCHAR(500) DEFAULT NULL,
    approved_at TIMESTAMP DEFAULT NULL,
    approved_by BIGINT DEFAULT NULL,
    posted_at TIMESTAMP DEFAULT NULL,
    voided_at TIMESTAMP DEFAULT NULL,
    voided_by BIGINT DEFAULT NULL,
    void_reason VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_voucher PRIMARY KEY (id),
    CONSTRAINT uk_fin_voucher_no UNIQUE (voucher_no)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_fin_voucher_type ON fin_voucher (voucher_type);
CREATE INDEX IF NOT EXISTS idx_fin_voucher_date ON fin_voucher (voucher_date);
CREATE INDEX IF NOT EXISTS idx_fin_voucher_period ON fin_voucher (accounting_period);
CREATE INDEX IF NOT EXISTS idx_fin_voucher_status ON fin_voucher (status);
CREATE INDEX IF NOT EXISTS idx_fin_voucher_source ON fin_voucher (source_type, source_id);

-- 添加表注释
COMMENT ON TABLE fin_voucher IS '会计凭证表';

-- 添加字段注释
COMMENT ON COLUMN fin_voucher.id IS '主键ID';
COMMENT ON COLUMN fin_voucher.voucher_no IS '凭证编号';
COMMENT ON COLUMN fin_voucher.voucher_type IS '凭证类型：1-收款凭证 2-付款凭证 3-转账凭证 4-销售凭证 5-采购凭证';
COMMENT ON COLUMN fin_voucher.voucher_date IS '凭证日期';
COMMENT ON COLUMN fin_voucher.accounting_period IS '会计期间';
COMMENT ON COLUMN fin_voucher.source_type IS '来源类型';
COMMENT ON COLUMN fin_voucher.source_id IS '来源ID';
COMMENT ON COLUMN fin_voucher.source_no IS '来源单号';
COMMENT ON COLUMN fin_voucher.total_debit IS '借方合计';
COMMENT ON COLUMN fin_voucher.total_credit IS '贷方合计';
COMMENT ON COLUMN fin_voucher.entry_count IS '分录数量';
COMMENT ON COLUMN fin_voucher.status IS '状态：1-待审核 2-已审核 3-已过账 4-已作废';
COMMENT ON COLUMN fin_voucher.description IS '摘要';
COMMENT ON COLUMN fin_voucher.approved_at IS '审核时间';
COMMENT ON COLUMN fin_voucher.approved_by IS '审核人ID';
COMMENT ON COLUMN fin_voucher.posted_at IS '过账时间';
COMMENT ON COLUMN fin_voucher.voided_at IS '作废时间';
COMMENT ON COLUMN fin_voucher.voided_by IS '作废人ID';
COMMENT ON COLUMN fin_voucher.void_reason IS '作废原因';
COMMENT ON COLUMN fin_voucher.created_at IS '创建时间';
COMMENT ON COLUMN fin_voucher.created_by IS '创建人ID';
COMMENT ON COLUMN fin_voucher.updated_at IS '更新时间';
COMMENT ON COLUMN fin_voucher.updated_by IS '更新人ID';
COMMENT ON COLUMN fin_voucher.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN fin_voucher.version IS '乐观锁版本号';
