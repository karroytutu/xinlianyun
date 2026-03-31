-- 优惠券模板表
CREATE TABLE mkt_coupon (
    id BIGINT NOT NULL,
    coupon_no VARCHAR(32) NOT NULL,
    coupon_name VARCHAR(100) NOT NULL,
    coupon_type VARCHAR(20) NOT NULL,
    promotion_id BIGINT,
    activity_id BIGINT,
    description VARCHAR(500),
    discount_value DECIMAL(10,2) NOT NULL,
    min_order_amount DECIMAL(10,2),
    max_discount_amount DECIMAL(10,2),
    valid_type VARCHAR(20) NOT NULL,
    valid_start_date DATE,
    valid_end_date DATE,
    valid_days INTEGER,
    total_quantity INTEGER NOT NULL,
    issued_quantity INTEGER NOT NULL DEFAULT 0,
    used_quantity INTEGER NOT NULL DEFAULT 0,
    per_limit INTEGER NOT NULL DEFAULT 1,
    apply_scope VARCHAR(20) NOT NULL DEFAULT 'ALL',
    apply_product_ids JSONB,
    apply_category_ids JSONB,
    customer_scope VARCHAR(20) NOT NULL DEFAULT 'ALL',
    customer_level_ids JSONB,
    customer_ids JSONB,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    issue_start_time TIMESTAMP,
    issue_end_time TIMESTAMP,
    approved_at TIMESTAMP,
    approved_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    remark VARCHAR(500),

    CONSTRAINT pk_coupon PRIMARY KEY (id),
    CONSTRAINT uk_coupon_no UNIQUE (coupon_no),
    CONSTRAINT chk_coupon_type CHECK (coupon_type IN ('FULL_REDUCTION', 'DISCOUNT', 'CASH', 'GIFT')),
    CONSTRAINT chk_coupon_status CHECK (status IN ('DRAFT', 'PENDING', 'APPROVED', 'RELEASING', 'ISSUED', 'EXHAUSTED', 'REJECTED')),
    CONSTRAINT chk_coupon_valid_type CHECK (valid_type IN ('FIXED_DATE', 'RELATIVE_DAYS'))
);

-- 创建索引
CREATE INDEX idx_coupon_status ON mkt_coupon (status);
CREATE INDEX idx_coupon_type ON mkt_coupon (coupon_type, status);
CREATE INDEX idx_coupon_promotion ON mkt_coupon (promotion_id);
CREATE INDEX idx_coupon_activity ON mkt_coupon (activity_id);
CREATE INDEX idx_coupon_issue_time ON mkt_coupon (issue_start_time, issue_end_time);

-- 添加注释
COMMENT ON TABLE mkt_coupon IS '优惠券模板表';
COMMENT ON COLUMN mkt_coupon.id IS '主键ID';
COMMENT ON COLUMN mkt_coupon.coupon_no IS '优惠券模板编号';
COMMENT ON COLUMN mkt_coupon.coupon_name IS '优惠券名称';
COMMENT ON COLUMN mkt_coupon.coupon_type IS '优惠券类型：FULL_REDUCTION-满减券,DISCOUNT-折扣券,CASH-立减券,GIFT-赠品券';
COMMENT ON COLUMN mkt_coupon.discount_value IS '优惠值：满减券/立减券为金额，折扣券为折扣率';
COMMENT ON COLUMN mkt_coupon.min_order_amount IS '最低订单金额门槛';
COMMENT ON COLUMN mkt_coupon.max_discount_amount IS '最大优惠金额（折扣券专用）';
COMMENT ON COLUMN mkt_coupon.valid_type IS '有效期类型：FIXED_DATE-固定日期,RELATIVE_DAYS-相对天数';
COMMENT ON COLUMN mkt_coupon.valid_start_date IS '固定有效期-开始日期';
COMMENT ON COLUMN mkt_coupon.valid_end_date IS '固定有效期-结束日期';
COMMENT ON COLUMN mkt_coupon.valid_days IS '相对有效期-天数';
COMMENT ON COLUMN mkt_coupon.total_quantity IS '发放总数量';
COMMENT ON COLUMN mkt_coupon.issued_quantity IS '已发放数量';
COMMENT ON COLUMN mkt_coupon.used_quantity IS '已使用数量';
COMMENT ON COLUMN mkt_coupon.per_limit IS '每人限领数量';
COMMENT ON COLUMN mkt_coupon.apply_scope IS '适用范围：ALL-全部,PRODUCT-指定商品,CATEGORY-指定分类';
COMMENT ON COLUMN mkt_coupon.customer_scope IS '客户范围：ALL-全部,LEVEL-指定等级,SPECIFIC-指定客户';
COMMENT ON COLUMN mkt_coupon.status IS '状态：DRAFT-草稿,PENDING-待审批,APPROVED-已审批,RELEASING-发放中,ISSUED-已发放,EXHAUSTED-已用尽,REJECTED-已驳回';
