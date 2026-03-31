-- =============================================
-- 鑫链云ERP系统 - 财务服务
-- 数据库: xly_erp_finance_db
-- 版本: V1.0.8
-- 说明: 创建核销日志表 fin_settlement_log
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建核销日志表
CREATE TABLE IF NOT EXISTS fin_settlement_log (
    id BIGINT NOT NULL DEFAULT next_id(),
    settlement_no VARCHAR(30) NOT NULL,
    settlement_type SMALLINT NOT NULL,
    receivable_id BIGINT DEFAULT NULL,
    payable_id BIGINT DEFAULT NULL,
    receipt_id BIGINT DEFAULT NULL,
    payment_id BIGINT DEFAULT NULL,
    settlement_amount DECIMAL(18,2) NOT NULL,
    before_amount DECIMAL(18,2) NOT NULL,
    after_amount DECIMAL(18,2) NOT NULL,
    settlement_date DATE NOT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_settlement_log PRIMARY KEY (id),
    CONSTRAINT uk_fin_settlement_log_no UNIQUE (settlement_no)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_fin_settlement_log_type ON fin_settlement_log (settlement_type);
CREATE INDEX IF NOT EXISTS idx_fin_settlement_log_receivable_id ON fin_settlement_log (receivable_id);
CREATE INDEX IF NOT EXISTS idx_fin_settlement_log_payable_id ON fin_settlement_log (payable_id);
CREATE INDEX IF NOT EXISTS idx_fin_settlement_log_receipt_id ON fin_settlement_log (receipt_id);
CREATE INDEX IF NOT EXISTS idx_fin_settlement_log_payment_id ON fin_settlement_log (payment_id);
CREATE INDEX IF NOT EXISTS idx_fin_settlement_log_date ON fin_settlement_log (settlement_date);

-- 添加表注释
COMMENT ON TABLE fin_settlement_log IS '核销日志表';

-- 添加字段注释
COMMENT ON COLUMN fin_settlement_log.id IS '主键ID';
COMMENT ON COLUMN fin_settlement_log.settlement_no IS '核销单号';
COMMENT ON COLUMN fin_settlement_log.settlement_type IS '核销类型：1-收款核销 2-付款核销 3-冲抵核销';
COMMENT ON COLUMN fin_settlement_log.receivable_id IS '应收ID';
COMMENT ON COLUMN fin_settlement_log.payable_id IS '应付ID';
COMMENT ON COLUMN fin_settlement_log.receipt_id IS '收款单ID';
COMMENT ON COLUMN fin_settlement_log.payment_id IS '付款单ID';
COMMENT ON COLUMN fin_settlement_log.settlement_amount IS '核销金额';
COMMENT ON COLUMN fin_settlement_log.before_amount IS '核销前金额';
COMMENT ON COLUMN fin_settlement_log.after_amount IS '核销后金额';
COMMENT ON COLUMN fin_settlement_log.settlement_date IS '核销日期';
COMMENT ON COLUMN fin_settlement_log.remark IS '备注';
COMMENT ON COLUMN fin_settlement_log.created_at IS '创建时间';
COMMENT ON COLUMN fin_settlement_log.created_by IS '创建人ID';
COMMENT ON COLUMN fin_settlement_log.updated_at IS '更新时间';
COMMENT ON COLUMN fin_settlement_log.updated_by IS '更新人ID';
COMMENT ON COLUMN fin_settlement_log.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN fin_settlement_log.version IS '乐观锁版本号';
