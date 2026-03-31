-- 促销方案表
CREATE TABLE mkt_promotion (
    id BIGINT NOT NULL,
    promotion_no VARCHAR(32) NOT NULL,
    promotion_name VARCHAR(100) NOT NULL,
    promotion_type VARCHAR(20) NOT NULL,
    activity_id BIGINT,
    description VARCHAR(500),
    rule_config JSONB NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    applicable_scope VARCHAR(20) NOT NULL DEFAULT 'ALL',
    customer_level_ids JSONB,
    warehouse_ids JSONB,
    product_ids JSONB,
    customer_ids JSONB,
    priority INTEGER NOT NULL DEFAULT 100,
    max_usage_count INTEGER,
    used_count INTEGER NOT NULL DEFAULT 0,
    approved_at TIMESTAMP,
    approved_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    remark VARCHAR(500),

    CONSTRAINT pk_promotion PRIMARY KEY (id),
    CONSTRAINT uk_promotion_no UNIQUE (promotion_no),
    CONSTRAINT chk_promotion_type CHECK (promotion_type IN ('SPECIAL_PRICE', 'FULL_REDUCTION', 'FULL_GIFT')),
    CONSTRAINT chk_promotion_status CHECK (status IN ('DRAFT', 'PENDING', 'APPROVED', 'ACTIVE', 'SUSPENDED', 'FINISHED', 'REJECTED')),
    CONSTRAINT chk_promotion_time CHECK (start_time < end_time)
);

-- 创建索引
CREATE INDEX idx_promotion_status ON mkt_promotion (status);
CREATE INDEX idx_promotion_time ON mkt_promotion (start_time, end_time);
CREATE INDEX idx_promotion_activity ON mkt_promotion (activity_id);
CREATE INDEX idx_promotion_type ON mkt_promotion (promotion_type, status);

-- 添加注释
COMMENT ON TABLE mkt_promotion IS '促销方案表';
COMMENT ON COLUMN mkt_promotion.id IS '主键ID';
COMMENT ON COLUMN mkt_promotion.promotion_no IS '促销编号';
COMMENT ON COLUMN mkt_promotion.promotion_name IS '促销名称';
COMMENT ON COLUMN mkt_promotion.promotion_type IS '促销类型：SPECIAL_PRICE-特价,FULL_REDUCTION-满减,FULL_GIFT-满赠';
COMMENT ON COLUMN mkt_promotion.activity_id IS '关联活动ID';
COMMENT ON COLUMN mkt_promotion.rule_config IS '促销规则配置(JSON格式)';
COMMENT ON COLUMN mkt_promotion.status IS '状态：DRAFT-草稿,PENDING-待审批,APPROVED-已审批,ACTIVE-生效中,SUSPENDED-已暂停,FINISHED-已结束,REJECTED-已驳回';
COMMENT ON COLUMN mkt_promotion.applicable_scope IS '适用范围：ALL-全部,CUSTOMER_LEVEL-客户等级,PRODUCT-指定商品,CUSTOMER-指定客户';
COMMENT ON COLUMN mkt_promotion.customer_level_ids IS '适用客户等级ID列表(JSONB)';
COMMENT ON COLUMN mkt_promotion.warehouse_ids IS '适用仓库ID列表(JSONB)';
COMMENT ON COLUMN mkt_promotion.product_ids IS '适用商品ID列表(JSONB)';
COMMENT ON COLUMN mkt_promotion.customer_ids IS '指定客户ID列表(JSONB)';
COMMENT ON COLUMN mkt_promotion.priority IS '优先级（数值越小优先级越高）';
COMMENT ON COLUMN mkt_promotion.max_usage_count IS '最大使用次数限制';
COMMENT ON COLUMN mkt_promotion.used_count IS '已使用次数';
COMMENT ON COLUMN mkt_promotion.approved_at IS '审批通过时间';
COMMENT ON COLUMN mkt_promotion.approved_by IS '审批人ID';
COMMENT ON COLUMN mkt_promotion.remark IS '备注';
