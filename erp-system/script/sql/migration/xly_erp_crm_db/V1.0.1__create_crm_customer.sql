-- =============================================
-- 鑫链云ERP系统 - 客户关系库
-- 数据库: xly_erp_crm_db
-- 版本: V1.0.1
-- 说明: 创建客户档案表 crm_customer
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建客户档案表
CREATE TABLE IF NOT EXISTS crm_customer (
    id BIGINT NOT NULL DEFAULT next_id(),
    customer_code VARCHAR(50) NOT NULL,
    customer_name VARCHAR(200) NOT NULL,
    customer_type SMALLINT NOT NULL DEFAULT 1,
    status SMALLINT NOT NULL DEFAULT 1,
    credit_limit DECIMAL(18,4) NOT NULL DEFAULT 0,
    credit_used DECIMAL(18,4) NOT NULL DEFAULT 0,
    payment_days INT NOT NULL DEFAULT 15,
    salesperson_id BIGINT,
    salesperson_name VARCHAR(50),
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    address VARCHAR(500),
    phone VARCHAR(20),
    email VARCHAR(100),
    fax VARCHAR(20),
    business_license VARCHAR(50),
    tax_number VARCHAR(50),
    bank_name VARCHAR(100),
    bank_account VARCHAR(50),
    total_order_count INT NOT NULL DEFAULT 0,
    total_order_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    total_paid_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    last_order_time TIMESTAMP,
    last_payment_time TIMESTAMP,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_crm_customer PRIMARY KEY (id),
    CONSTRAINT uk_crm_customer_code UNIQUE (customer_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_crm_customer_name ON crm_customer (customer_name);
CREATE INDEX IF NOT EXISTS idx_crm_customer_type ON crm_customer (customer_type);
CREATE INDEX IF NOT EXISTS idx_crm_customer_status ON crm_customer (status);
CREATE INDEX IF NOT EXISTS idx_crm_customer_salesperson ON crm_customer (salesperson_id);
CREATE INDEX IF NOT EXISTS idx_crm_customer_city ON crm_customer (city);

-- 添加表注释
COMMENT ON TABLE crm_customer IS '客户档案表';

-- 添加字段注释
COMMENT ON COLUMN crm_customer.id IS '主键ID';
COMMENT ON COLUMN crm_customer.customer_code IS '客户编码（唯一）';
COMMENT ON COLUMN crm_customer.customer_name IS '客户名称';
COMMENT ON COLUMN crm_customer.customer_type IS '客户类型：1-超市 2-便利店 3-二批商 4-KA客户';
COMMENT ON COLUMN crm_customer.status IS '状态：1-潜在 2-正式 3-停用 4-黑名单';
COMMENT ON COLUMN crm_customer.credit_limit IS '信用额度';
COMMENT ON COLUMN crm_customer.credit_used IS '已用额度';
COMMENT ON COLUMN crm_customer.payment_days IS '账期（天）';
COMMENT ON COLUMN crm_customer.salesperson_id IS '负责销售员ID';
COMMENT ON COLUMN crm_customer.salesperson_name IS '负责销售员名称';
COMMENT ON COLUMN crm_customer.province IS '省';
COMMENT ON COLUMN crm_customer.city IS '市';
COMMENT ON COLUMN crm_customer.district IS '区';
COMMENT ON COLUMN crm_customer.address IS '详细地址';
COMMENT ON COLUMN crm_customer.phone IS '电话';
COMMENT ON COLUMN crm_customer.email IS '电子邮件';
COMMENT ON COLUMN crm_customer.fax IS '传真';
COMMENT ON COLUMN crm_customer.business_license IS '营业执照号';
COMMENT ON COLUMN crm_customer.tax_number IS '税号';
COMMENT ON COLUMN crm_customer.bank_name IS '开户银行';
COMMENT ON COLUMN crm_customer.bank_account IS '银行账号';
COMMENT ON COLUMN crm_customer.total_order_count IS '累计订单数';
COMMENT ON COLUMN crm_customer.total_order_amount IS '累计订单金额';
COMMENT ON COLUMN crm_customer.total_paid_amount IS '累计已付金额';
COMMENT ON COLUMN crm_customer.last_order_time IS '最后下单时间';
COMMENT ON COLUMN crm_customer.last_payment_time IS '最后收款时间';
COMMENT ON COLUMN crm_customer.remark IS '备注';
COMMENT ON COLUMN crm_customer.created_at IS '创建时间';
COMMENT ON COLUMN crm_customer.created_by IS '创建人ID';
COMMENT ON COLUMN crm_customer.updated_at IS '更新时间';
COMMENT ON COLUMN crm_customer.updated_by IS '更新人ID';
COMMENT ON COLUMN crm_customer.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN crm_customer.version IS '乐观锁版本号';
