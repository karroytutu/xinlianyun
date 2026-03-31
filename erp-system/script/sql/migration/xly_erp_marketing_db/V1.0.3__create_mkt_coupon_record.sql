-- 优惠券发放记录表
CREATE TABLE mkt_coupon_record (
    id BIGINT NOT NULL,
    coupon_no VARCHAR(32) NOT NULL,
    coupon_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'ISSUED',
    discount_value DECIMAL(10,2) NOT NULL,
    min_order_amount DECIMAL(10,2),
    max_discount_amount DECIMAL(10,2),
    valid_start_time TIMESTAMP NOT NULL,
    valid_end_time TIMESTAMP NOT NULL,
    issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    issued_by BIGINT,
    issue_type VARCHAR(20) NOT NULL DEFAULT 'SYSTEM',
    activity_id BIGINT,
    used_at TIMESTAMP,
    used_by BIGINT,
    order_no VARCHAR(32),
    order_amount DECIMAL(10,2),
    discount_amount DECIMAL(10,2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT pk_coupon_record PRIMARY KEY (id),
    CONSTRAINT uk_coupon_record_no UNIQUE (coupon_no),
    CONSTRAINT chk_coupon_record_status CHECK (status IN ('ISSUED', 'USED', 'EXPIRED')),
    CONSTRAINT chk_coupon_record_issue_type CHECK (issue_type IN ('SYSTEM', 'MANUAL', 'ACTIVITY'))
);

-- 创建索引
CREATE INDEX idx_coupon_record_coupon ON mkt_coupon_record (coupon_id);
CREATE INDEX idx_coupon_record_customer ON mkt_coupon_record (customer_id, status);
CREATE INDEX idx_coupon_record_status ON mkt_coupon_record (status, valid_end_time);
CREATE INDEX idx_coupon_record_used ON mkt_coupon_record (order_no);

-- 添加注释
COMMENT ON TABLE mkt_coupon_record IS '优惠券发放记录表';
COMMENT ON COLUMN mkt_coupon_record.id IS '主键ID';
COMMENT ON COLUMN mkt_coupon_record.coupon_no IS '优惠券唯一编号';
COMMENT ON COLUMN mkt_coupon_record.coupon_id IS '优惠券模板ID';
COMMENT ON COLUMN mkt_coupon_record.customer_id IS '领取客户ID';
COMMENT ON COLUMN mkt_coupon_record.customer_name IS '客户名称（冗余存储）';
COMMENT ON COLUMN mkt_coupon_record.status IS '状态：ISSUED-已发放,USED-已使用,EXPIRED-已过期';
COMMENT ON COLUMN mkt_coupon_record.discount_value IS '优惠值（从模板复制）';
COMMENT ON COLUMN mkt_coupon_record.min_order_amount IS '最低订单金额门槛（从模板复制）';
COMMENT ON COLUMN mkt_coupon_record.max_discount_amount IS '最大优惠金额（从模板复制）';
COMMENT ON COLUMN mkt_coupon_record.valid_start_time IS '有效期开始时间';
COMMENT ON COLUMN mkt_coupon_record.valid_end_time IS '有效期结束时间';
COMMENT ON COLUMN mkt_coupon_record.issued_at IS '发放时间';
COMMENT ON COLUMN mkt_coupon_record.issued_by IS '发放人ID（系统发放为空）';
COMMENT ON COLUMN mkt_coupon_record.issue_type IS '发放方式：SYSTEM-系统自动,MANUAL-手动,ACTIVITY-活动发放';
COMMENT ON COLUMN mkt_coupon_record.activity_id IS '来源活动ID';
COMMENT ON COLUMN mkt_coupon_record.used_at IS '使用时间';
COMMENT ON COLUMN mkt_coupon_record.used_by IS '使用人ID';
COMMENT ON COLUMN mkt_coupon_record.order_no IS '使用的订单编号';
COMMENT ON COLUMN mkt_coupon_record.order_amount IS '使用时的订单金额';
COMMENT ON COLUMN mkt_coupon_record.discount_amount IS '实际优惠金额';
