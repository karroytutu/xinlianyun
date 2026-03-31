-- =============================================
-- 鑫链云ERP系统 - 基础资料库
-- 数据库: xly_erp_basics_db
-- 版本: V1.0.5
-- 说明: 创建供应商表 mst_supplier
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建供应商表
CREATE TABLE IF NOT EXISTS mst_supplier (
    id BIGINT NOT NULL DEFAULT next_id(),
    supplier_code VARCHAR(50) NOT NULL,
    supplier_name VARCHAR(200) NOT NULL,
    supplier_level SMALLINT NOT NULL DEFAULT 3,
    contact VARCHAR(50) DEFAULT NULL,
    phone VARCHAR(20) DEFAULT NULL,
    email VARCHAR(100) DEFAULT NULL,
    address VARCHAR(500) DEFAULT NULL,
    bank_name VARCHAR(100) DEFAULT NULL,
    bank_account VARCHAR(50) DEFAULT NULL,
    tax_no VARCHAR(50) DEFAULT NULL,
    payment_days INT NOT NULL DEFAULT 15,
    credit_limit DECIMAL(18,2) DEFAULT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_supplier PRIMARY KEY (id),
    CONSTRAINT uk_mst_supplier_code UNIQUE (supplier_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_mst_supplier_level ON mst_supplier (supplier_level);
CREATE INDEX IF NOT EXISTS idx_mst_supplier_status ON mst_supplier (status);
CREATE INDEX IF NOT EXISTS idx_mst_supplier_name ON mst_supplier (supplier_name);

-- 添加表注释
COMMENT ON TABLE mst_supplier IS '供应商表';

-- 添加字段注释
COMMENT ON COLUMN mst_supplier.id IS '主键ID';
COMMENT ON COLUMN mst_supplier.supplier_code IS '供应商编码';
COMMENT ON COLUMN mst_supplier.supplier_name IS '供应商名称';
COMMENT ON COLUMN mst_supplier.supplier_level IS '等级：1-战略 2-重点 3-普通';
COMMENT ON COLUMN mst_supplier.contact IS '联系人';
COMMENT ON COLUMN mst_supplier.phone IS '联系电话';
COMMENT ON COLUMN mst_supplier.email IS '邮箱';
COMMENT ON COLUMN mst_supplier.address IS '地址';
COMMENT ON COLUMN mst_supplier.bank_name IS '开户银行';
COMMENT ON COLUMN mst_supplier.bank_account IS '银行账号';
COMMENT ON COLUMN mst_supplier.tax_no IS '税号';
COMMENT ON COLUMN mst_supplier.payment_days IS '账期（天）';
COMMENT ON COLUMN mst_supplier.credit_limit IS '信用额度';
COMMENT ON COLUMN mst_supplier.status IS '状态：1-合作中 0-已停用';
COMMENT ON COLUMN mst_supplier.remark IS '备注';
COMMENT ON COLUMN mst_supplier.created_at IS '创建时间';
COMMENT ON COLUMN mst_supplier.created_by IS '创建人ID';
COMMENT ON COLUMN mst_supplier.updated_at IS '更新时间';
COMMENT ON COLUMN mst_supplier.updated_by IS '更新人ID';
COMMENT ON COLUMN mst_supplier.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN mst_supplier.version IS '乐观锁版本号';
