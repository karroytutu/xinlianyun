-- =============================================
-- 鑫链云ERP系统 - 客户关系库
-- 数据库: xly_erp_crm_db
-- 版本: V1.0.3
-- 说明: 创建拜访记录表 crm_visit
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建拜访记录表
CREATE TABLE IF NOT EXISTS crm_visit (
    id BIGINT NOT NULL DEFAULT next_id(),
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200),
    salesperson_id BIGINT NOT NULL,
    salesperson_name VARCHAR(50),
    visit_type SMALLINT NOT NULL DEFAULT 1,
    visit_time TIMESTAMP NOT NULL,
    visit_duration INT,
    visit_purpose SMALLINT NOT NULL DEFAULT 1,
    content TEXT,
    result TEXT,
    next_action VARCHAR(500),
    next_visit_time TIMESTAMP,
    photos JSONB,
    location VARCHAR(100),
    latitude DECIMAL(10,7),
    longitude DECIMAL(10,7),
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_crm_visit PRIMARY KEY (id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_crm_visit_customer ON crm_visit (customer_id);
CREATE INDEX IF NOT EXISTS idx_crm_visit_salesperson ON crm_visit (salesperson_id);
CREATE INDEX IF NOT EXISTS idx_crm_visit_time ON crm_visit (visit_time);
CREATE INDEX IF NOT EXISTS idx_crm_visit_type ON crm_visit (visit_type);

-- 添加表注释
COMMENT ON TABLE crm_visit IS '拜访记录表';

-- 添加字段注释
COMMENT ON COLUMN crm_visit.id IS '主键ID';
COMMENT ON COLUMN crm_visit.customer_id IS '客户ID';
COMMENT ON COLUMN crm_visit.customer_name IS '客户名称（冗余）';
COMMENT ON COLUMN crm_visit.salesperson_id IS '拜访人ID';
COMMENT ON COLUMN crm_visit.salesperson_name IS '拜访人名称';
COMMENT ON COLUMN crm_visit.visit_type IS '拜访类型：1-上门 2-电话 3-微信';
COMMENT ON COLUMN crm_visit.visit_time IS '拜访时间';
COMMENT ON COLUMN crm_visit.visit_duration IS '拜访时长（分钟）';
COMMENT ON COLUMN crm_visit.visit_purpose IS '拜访目的：1-日常维护 2-新品推广 3-问题跟进 4-收款 5-其他';
COMMENT ON COLUMN crm_visit.content IS '拜访内容';
COMMENT ON COLUMN crm_visit.result IS '拜访结果';
COMMENT ON COLUMN crm_visit.next_action IS '下一步行动';
COMMENT ON COLUMN crm_visit.next_visit_time IS '下次计划拜访时间';
COMMENT ON COLUMN crm_visit.photos IS '拜访照片URL列表';
COMMENT ON COLUMN crm_visit.location IS '拜访地点/签到位置';
COMMENT ON COLUMN crm_visit.latitude IS '纬度';
COMMENT ON COLUMN crm_visit.longitude IS '经度';
COMMENT ON COLUMN crm_visit.remark IS '备注';
COMMENT ON COLUMN crm_visit.created_at IS '创建时间';
COMMENT ON COLUMN crm_visit.created_by IS '创建人ID';
COMMENT ON COLUMN crm_visit.updated_at IS '更新时间';
COMMENT ON COLUMN crm_visit.updated_by IS '更新人ID';
COMMENT ON COLUMN crm_visit.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN crm_visit.version IS '乐观锁版本号';
