-- =============================================
-- 鑫链云ERP系统 - 客户关系库
-- 数据库: xly_erp_crm_db
-- 版本: V1.0.2
-- 说明: 创建联系人表 crm_contact
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建联系人表
CREATE TABLE IF NOT EXISTS crm_contact (
    id BIGINT NOT NULL DEFAULT next_id(),
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200),
    contact_name VARCHAR(50) NOT NULL,
    position VARCHAR(50),
    phone VARCHAR(20),
    mobile VARCHAR(20),
    email VARCHAR(100),
    wechat VARCHAR(50),
    is_default SMALLINT NOT NULL DEFAULT 0,
    is_decision_maker SMALLINT NOT NULL DEFAULT 0,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_crm_contact PRIMARY KEY (id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_crm_contact_customer ON crm_contact (customer_id);
CREATE INDEX IF NOT EXISTS idx_crm_contact_name ON crm_contact (contact_name);
CREATE INDEX IF NOT EXISTS idx_crm_contact_phone ON crm_contact (phone);

-- 添加表注释
COMMENT ON TABLE crm_contact IS '联系人表';

-- 添加字段注释
COMMENT ON COLUMN crm_contact.id IS '主键ID';
COMMENT ON COLUMN crm_contact.customer_id IS '客户ID';
COMMENT ON COLUMN crm_contact.customer_name IS '客户名称（冗余）';
COMMENT ON COLUMN crm_contact.contact_name IS '联系人姓名';
COMMENT ON COLUMN crm_contact.position IS '职位';
COMMENT ON COLUMN crm_contact.phone IS '座机';
COMMENT ON COLUMN crm_contact.mobile IS '手机';
COMMENT ON COLUMN crm_contact.email IS '邮箱';
COMMENT ON COLUMN crm_contact.wechat IS '微信号';
COMMENT ON COLUMN crm_contact.is_default IS '是否默认联系人：0-否 1-是';
COMMENT ON COLUMN crm_contact.is_decision_maker IS '是否决策人：0-否 1-是';
COMMENT ON COLUMN crm_contact.remark IS '备注';
COMMENT ON COLUMN crm_contact.created_at IS '创建时间';
COMMENT ON COLUMN crm_contact.created_by IS '创建人ID';
COMMENT ON COLUMN crm_contact.updated_at IS '更新时间';
COMMENT ON COLUMN crm_contact.updated_by IS '更新人ID';
COMMENT ON COLUMN crm_contact.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN crm_contact.version IS '乐观锁版本号';
