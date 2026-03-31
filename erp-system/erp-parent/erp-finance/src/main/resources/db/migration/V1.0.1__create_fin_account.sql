-- =============================================
-- 鑫链云ERP系统 - 财务服务
-- 数据库: xly_erp_finance_db
-- 版本: V1.0.1
-- 说明: 创建财务账户表 fin_account
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建财务账户表
CREATE TABLE IF NOT EXISTS fin_account (
    id BIGINT NOT NULL DEFAULT next_id(),
    account_code VARCHAR(30) NOT NULL,
    account_name VARCHAR(100) NOT NULL,
    account_type SMALLINT NOT NULL,
    bank_name VARCHAR(100) DEFAULT NULL,
    bank_account VARCHAR(50) DEFAULT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    balance DECIMAL(18,2) NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    is_default SMALLINT NOT NULL DEFAULT 0,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_account PRIMARY KEY (id),
    CONSTRAINT uk_fin_account_code UNIQUE (account_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_fin_account_type ON fin_account (account_type);
CREATE INDEX IF NOT EXISTS idx_fin_account_status ON fin_account (status);

-- 添加表注释
COMMENT ON TABLE fin_account IS '财务账户表';

-- 添加字段注释
COMMENT ON COLUMN fin_account.id IS '主键ID';
COMMENT ON COLUMN fin_account.account_code IS '账户编码';
COMMENT ON COLUMN fin_account.account_name IS '账户名称';
COMMENT ON COLUMN fin_account.account_type IS '账户类型：1-银行账户 2-现金账户 3-第三方支付';
COMMENT ON COLUMN fin_account.bank_name IS '银行名称';
COMMENT ON COLUMN fin_account.bank_account IS '银行账号';
COMMENT ON COLUMN fin_account.currency IS '币种';
COMMENT ON COLUMN fin_account.balance IS '当前余额';
COMMENT ON COLUMN fin_account.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN fin_account.is_default IS '是否默认账户：1-是 0-否';
COMMENT ON COLUMN fin_account.remark IS '备注';
COMMENT ON COLUMN fin_account.created_at IS '创建时间';
COMMENT ON COLUMN fin_account.created_by IS '创建人ID';
COMMENT ON COLUMN fin_account.updated_at IS '更新时间';
COMMENT ON COLUMN fin_account.updated_by IS '更新人ID';
COMMENT ON COLUMN fin_account.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN fin_account.version IS '乐观锁版本号';
