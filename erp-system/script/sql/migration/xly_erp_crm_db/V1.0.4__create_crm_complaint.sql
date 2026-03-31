-- =============================================
-- 鑫链云ERP系统 - 客户关系库
-- 数据库: xly_erp_crm_db
-- 版本: V1.0.4
-- 说明: 创建投诉建议表 crm_complaint
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建投诉建议表
CREATE TABLE IF NOT EXISTS crm_complaint (
    id BIGINT NOT NULL DEFAULT next_id(),
    complaint_no VARCHAR(50) NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200),
    contact_name VARCHAR(50),
    contact_phone VARCHAR(20),
    complaint_type SMALLINT NOT NULL DEFAULT 1,
    complaint_category SMALLINT NOT NULL DEFAULT 5,
    priority SMALLINT NOT NULL DEFAULT 2,
    status SMALLINT NOT NULL DEFAULT 1,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    order_no VARCHAR(50),
    order_id BIGINT,
    product_id BIGINT,
    product_name VARCHAR(200),
    attachments JSONB,
    handler_id BIGINT,
    handler_name VARCHAR(50),
    handle_time TIMESTAMP,
    handle_result TEXT,
    handle_attachments JSONB,
    satisfaction SMALLINT,
    feedback VARCHAR(500),
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_crm_complaint PRIMARY KEY (id),
    CONSTRAINT uk_crm_complaint_no UNIQUE (complaint_no)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_crm_complaint_customer ON crm_complaint (customer_id);
CREATE INDEX IF NOT EXISTS idx_crm_complaint_type ON crm_complaint (complaint_type);
CREATE INDEX IF NOT EXISTS idx_crm_complaint_status ON crm_complaint (status);
CREATE INDEX IF NOT EXISTS idx_crm_complaint_handler ON crm_complaint (handler_id);
CREATE INDEX IF NOT EXISTS idx_crm_complaint_time ON crm_complaint (created_at);

-- 添加表注释
COMMENT ON TABLE crm_complaint IS '投诉建议表';

-- 添加字段注释
COMMENT ON COLUMN crm_complaint.id IS '主键ID';
COMMENT ON COLUMN crm_complaint.complaint_no IS '投诉单号（唯一，系统生成 CP+yyyyMMdd+4位序号）';
COMMENT ON COLUMN crm_complaint.customer_id IS '客户ID';
COMMENT ON COLUMN crm_complaint.customer_name IS '客户名称';
COMMENT ON COLUMN crm_complaint.contact_name IS '联系人姓名';
COMMENT ON COLUMN crm_complaint.contact_phone IS '联系电话';
COMMENT ON COLUMN crm_complaint.complaint_type IS '类型：1-投诉 2-建议';
COMMENT ON COLUMN crm_complaint.complaint_category IS '分类：1-产品质量 2-配送服务 3-价格问题 4-售后服务 5-其他';
COMMENT ON COLUMN crm_complaint.priority IS '优先级：1-紧急 2-普通 3-低优先级';
COMMENT ON COLUMN crm_complaint.status IS '状态：1-待处理 2-处理中 3-已处理 4-已关闭';
COMMENT ON COLUMN crm_complaint.title IS '投诉标题';
COMMENT ON COLUMN crm_complaint.content IS '投诉内容';
COMMENT ON COLUMN crm_complaint.order_no IS '关联订单号';
COMMENT ON COLUMN crm_complaint.order_id IS '关联订单ID';
COMMENT ON COLUMN crm_complaint.product_id IS '关联商品ID';
COMMENT ON COLUMN crm_complaint.product_name IS '关联商品名称';
COMMENT ON COLUMN crm_complaint.attachments IS '附件URL列表';
COMMENT ON COLUMN crm_complaint.handler_id IS '处理人ID';
COMMENT ON COLUMN crm_complaint.handler_name IS '处理人名称';
COMMENT ON COLUMN crm_complaint.handle_time IS '处理时间';
COMMENT ON COLUMN crm_complaint.handle_result IS '处理结果';
COMMENT ON COLUMN crm_complaint.handle_attachments IS '处理附件列表';
COMMENT ON COLUMN crm_complaint.satisfaction IS '满意度：1-非常不满意 2-不满意 3-一般 4-满意 5-非常满意';
COMMENT ON COLUMN crm_complaint.feedback IS '客户反馈';
COMMENT ON COLUMN crm_complaint.remark IS '备注';
COMMENT ON COLUMN crm_complaint.created_at IS '创建时间';
COMMENT ON COLUMN crm_complaint.created_by IS '创建人ID';
COMMENT ON COLUMN crm_complaint.updated_at IS '更新时间';
COMMENT ON COLUMN crm_complaint.updated_by IS '更新人ID';
COMMENT ON COLUMN crm_complaint.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN crm_complaint.version IS '乐观锁版本号';
