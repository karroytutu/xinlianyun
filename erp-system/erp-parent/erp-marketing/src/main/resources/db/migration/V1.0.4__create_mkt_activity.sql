-- 营销活动表
CREATE TABLE mkt_activity (
    id BIGINT NOT NULL,
    activity_no VARCHAR(32) NOT NULL,
    activity_name VARCHAR(100) NOT NULL,
    activity_type VARCHAR(20) NOT NULL,
    description VARCHAR(500),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    budget DECIMAL(12,2),
    used_budget DECIMAL(12,2) NOT NULL DEFAULT 0,
    target_customer_scope VARCHAR(20) NOT NULL DEFAULT 'ALL',
    target_customer_level_ids JSONB,
    target_area_ids JSONB,
    promotion_ids JSONB,
    coupon_ids JSONB,
    kpi_target JSONB,
    kpi_actual JSONB,
    approved_at TIMESTAMP,
    approved_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    remark VARCHAR(500),

    CONSTRAINT pk_activity PRIMARY KEY (id),
    CONSTRAINT uk_activity_no UNIQUE (activity_no),
    CONSTRAINT chk_activity_type CHECK (activity_type IN ('PROMOTION', 'COUPON', 'COMBINED')),
    CONSTRAINT chk_activity_status CHECK (status IN ('DRAFT', 'PENDING', 'APPROVED', 'EXECUTING', 'SUSPENDED', 'FINISHED', 'REJECTED')),
    CONSTRAINT chk_activity_time CHECK (start_time < end_time)
);

-- 创建索引
CREATE INDEX idx_activity_status ON mkt_activity (status);
CREATE INDEX idx_activity_time ON mkt_activity (start_time, end_time);
CREATE INDEX idx_activity_type ON mkt_activity (activity_type, status);

-- 添加注释
COMMENT ON TABLE mkt_activity IS '营销活动表';
COMMENT ON COLUMN mkt_activity.id IS '主键ID';
COMMENT ON COLUMN mkt_activity.activity_no IS '活动编号';
COMMENT ON COLUMN mkt_activity.activity_name IS '活动名称';
COMMENT ON COLUMN mkt_activity.activity_type IS '活动类型：PROMOTION-促销活动,COUPON-优惠券活动,COMBINED-组合活动';
COMMENT ON COLUMN mkt_activity.description IS '活动描述';
COMMENT ON COLUMN mkt_activity.start_time IS '活动开始时间';
COMMENT ON COLUMN mkt_activity.end_time IS '活动结束时间';
COMMENT ON COLUMN mkt_activity.status IS '状态：DRAFT-草稿,PENDING-待审批,APPROVED-已审批,EXECUTING-执行中,SUSPENDED-已暂停,FINISHED-已结束,REJECTED-已驳回';
COMMENT ON COLUMN mkt_activity.budget IS '活动预算';
COMMENT ON COLUMN mkt_activity.used_budget IS '已使用预算';
COMMENT ON COLUMN mkt_activity.target_customer_scope IS '目标客户范围：ALL-全部,LEVEL-等级,AREA-区域,NEW-新客户,OLD-老客户';
COMMENT ON COLUMN mkt_activity.target_customer_level_ids IS '目标客户等级ID列表(JSONB)';
COMMENT ON COLUMN mkt_activity.target_area_ids IS '目标区域ID列表(JSONB)';
COMMENT ON COLUMN mkt_activity.promotion_ids IS '关联促销ID列表(JSONB)';
COMMENT ON COLUMN mkt_activity.coupon_ids IS '关联优惠券模板ID列表(JSONB)';
COMMENT ON COLUMN mkt_activity.kpi_target IS 'KPI目标配置(JSONB)';
COMMENT ON COLUMN mkt_activity.kpi_actual IS 'KPI实际数据(JSONB)';
COMMENT ON COLUMN mkt_activity.approved_at IS '审批通过时间';
COMMENT ON COLUMN mkt_activity.approved_by IS '审批人ID';
COMMENT ON COLUMN mkt_activity.remark IS '备注';
