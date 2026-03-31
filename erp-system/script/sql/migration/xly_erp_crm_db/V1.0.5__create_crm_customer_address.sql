-- ============================================
-- 客户收货地址表
-- ============================================
CREATE TABLE IF NOT EXISTS crm_customer_address (
    id                  BIGINT          NOT NULL,
    customer_id         BIGINT          NOT NULL,
    contact_name        VARCHAR(50)     NOT NULL,
    phone               VARCHAR(20)     NOT NULL,
    province            VARCHAR(50)     NULL,
    city                VARCHAR(50)     NULL,
    district            VARCHAR(50)     NULL,
    detail_address      VARCHAR(200)    NOT NULL,
    is_default          SMALLINT        NOT NULL DEFAULT 0,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by          BIGINT          NULL,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by          BIGINT          NULL,
    is_deleted          SMALLINT        NOT NULL DEFAULT 0,
    version             BIGINT          NOT NULL DEFAULT 0,
    
    CONSTRAINT pk_crm_customer_address PRIMARY KEY (id)
);

-- 创建索引
CREATE INDEX idx_crm_customer_address_customer ON crm_customer_address (customer_id);

-- 添加注释
COMMENT ON TABLE crm_customer_address IS '客户收货地址表';
COMMENT ON COLUMN crm_customer_address.id IS '主键';
COMMENT ON COLUMN crm_customer_address.customer_id IS '客户ID';
COMMENT ON COLUMN crm_customer_address.contact_name IS '联系人姓名';
COMMENT ON COLUMN crm_customer_address.phone IS '联系电话';
COMMENT ON COLUMN crm_customer_address.province IS '省份';
COMMENT ON COLUMN crm_customer_address.city IS '城市';
COMMENT ON COLUMN crm_customer_address.district IS '区/县';
COMMENT ON COLUMN crm_customer_address.detail_address IS '详细地址';
COMMENT ON COLUMN crm_customer_address.is_default IS '是否默认地址：0-否 1-是';
COMMENT ON COLUMN crm_customer_address.created_at IS '创建时间';
COMMENT ON COLUMN crm_customer_address.created_by IS '创建人ID';
COMMENT ON COLUMN crm_customer_address.updated_at IS '更新时间';
COMMENT ON COLUMN crm_customer_address.updated_by IS '更新人ID';
COMMENT ON COLUMN crm_customer_address.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN crm_customer_address.version IS '乐观锁版本号';
