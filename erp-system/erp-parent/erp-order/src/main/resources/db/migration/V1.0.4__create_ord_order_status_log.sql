-- =============================================
-- 鑫链云ERP系统 - 订单业务库
-- 数据库: xly_erp_order_db
-- 版本: V1.0.4
-- 说明: 创建状态变更日志表(ord_order_status_log)和审批记录表(ord_order_approval)
-- =============================================

-- 设置search_path到dev schema（开发环境）
SET search_path TO dev;

-- ============================================
-- 1. 订单状态变更日志表
-- ============================================
CREATE TABLE IF NOT EXISTS ord_order_status_log (
    id BIGINT NOT NULL DEFAULT next_id(),
    order_id BIGINT NOT NULL,
    order_no VARCHAR(50) NOT NULL,
    order_type SMALLINT NOT NULL,
    old_status SMALLINT DEFAULT NULL,
    new_status SMALLINT NOT NULL,
    status_field VARCHAR(50) NOT NULL,
    change_reason VARCHAR(500) DEFAULT NULL,
    operator_id BIGINT DEFAULT NULL,
    operator_name VARCHAR(50) DEFAULT NULL,
    operate_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT DEFAULT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT DEFAULT NULL,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_order_status_log PRIMARY KEY (id)
);

-- 订单状态变更日志表索引
CREATE INDEX IF NOT EXISTS idx_ord_order_status_log_order_id ON dev.ord_order_status_log (order_id);
CREATE INDEX IF NOT EXISTS idx_ord_order_status_log_order_no ON dev.ord_order_status_log (order_no);
CREATE INDEX IF NOT EXISTS idx_ord_order_status_log_order_type ON dev.ord_order_status_log (order_type);
CREATE INDEX IF NOT EXISTS idx_ord_order_status_log_operate_time ON dev.ord_order_status_log (operate_time);
CREATE INDEX IF NOT EXISTS idx_ord_order_status_log_operator_id ON dev.ord_order_status_log (operator_id);

-- 订单状态变更日志表注释
COMMENT ON TABLE dev.ord_order_status_log IS '订单状态变更日志表';
COMMENT ON COLUMN dev.ord_order_status_log.id IS '主键ID';
COMMENT ON COLUMN dev.ord_order_status_log.order_id IS '订单ID';
COMMENT ON COLUMN dev.ord_order_status_log.order_no IS '订单号';
COMMENT ON COLUMN dev.ord_order_status_log.order_type IS '订单类型：1-销售订单 2-采购订单 3-退货订单';
COMMENT ON COLUMN dev.ord_order_status_log.old_status IS '原状态值';
COMMENT ON COLUMN dev.ord_order_status_log.new_status IS '新状态值';
COMMENT ON COLUMN dev.ord_order_status_log.status_field IS '状态字段：order_status/payment_status/delivery_status/return_status';
COMMENT ON COLUMN dev.ord_order_status_log.change_reason IS '变更原因';
COMMENT ON COLUMN dev.ord_order_status_log.operator_id IS '操作人ID';
COMMENT ON COLUMN dev.ord_order_status_log.operator_name IS '操作人姓名';
COMMENT ON COLUMN dev.ord_order_status_log.operate_time IS '操作时间';
COMMENT ON COLUMN dev.ord_order_status_log.remark IS '备注';
COMMENT ON COLUMN dev.ord_order_status_log.created_at IS '创建时间';
COMMENT ON COLUMN dev.ord_order_status_log.created_by IS '创建人ID';
COMMENT ON COLUMN dev.ord_order_status_log.updated_at IS '更新时间';
COMMENT ON COLUMN dev.ord_order_status_log.updated_by IS '更新人ID';
COMMENT ON COLUMN dev.ord_order_status_log.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN dev.ord_order_status_log.version IS '乐观锁版本号';

-- ============================================
-- 2. 订单审批记录表
-- ============================================
CREATE TABLE IF NOT EXISTS ord_order_approval (
    id BIGINT NOT NULL DEFAULT next_id(),
    order_id BIGINT NOT NULL,
    order_no VARCHAR(50) NOT NULL,
    order_type SMALLINT NOT NULL,
    approval_type SMALLINT NOT NULL,
    approval_status SMALLINT NOT NULL DEFAULT 1,
    approval_level INT NOT NULL DEFAULT 1,
    applicant_id BIGINT NOT NULL,
    applicant_name VARCHAR(50) DEFAULT NULL,
    apply_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    apply_reason VARCHAR(500) DEFAULT NULL,
    approver_id BIGINT DEFAULT NULL,
    approver_name VARCHAR(50) DEFAULT NULL,
    approval_time TIMESTAMP DEFAULT NULL,
    approval_remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT DEFAULT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT DEFAULT NULL,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_order_approval PRIMARY KEY (id)
);

-- 订单审批记录表索引
CREATE INDEX IF NOT EXISTS idx_ord_order_approval_order_id ON dev.ord_order_approval (order_id);
CREATE INDEX IF NOT EXISTS idx_ord_order_approval_order_no ON dev.ord_order_approval (order_no);
CREATE INDEX IF NOT EXISTS idx_ord_order_approval_order_type ON dev.ord_order_approval (order_type);
CREATE INDEX IF NOT EXISTS idx_ord_order_approval_status ON dev.ord_order_approval (approval_status);
CREATE INDEX IF NOT EXISTS idx_ord_order_approval_applicant_id ON dev.ord_order_approval (applicant_id);
CREATE INDEX IF NOT EXISTS idx_ord_order_approval_approver_id ON dev.ord_order_approval (approver_id);
CREATE INDEX IF NOT EXISTS idx_ord_order_approval_apply_time ON dev.ord_order_approval (apply_time);

-- 订单审批记录表注释
COMMENT ON TABLE dev.ord_order_approval IS '订单审批记录表';
COMMENT ON COLUMN dev.ord_order_approval.id IS '主键ID';
COMMENT ON COLUMN dev.ord_order_approval.order_id IS '订单ID';
COMMENT ON COLUMN dev.ord_order_approval.order_no IS '订单号';
COMMENT ON COLUMN dev.ord_order_approval.order_type IS '订单类型：1-销售订单 2-采购订单 3-退货订单';
COMMENT ON COLUMN dev.ord_order_approval.approval_type IS '审批类型：1-订单审批 2-取消审批 3-退货审批 4-特殊价格审批';
COMMENT ON COLUMN dev.ord_order_approval.approval_status IS '审批状态：1-待审批 2-审批通过 3-审批拒绝 4-已撤回';
COMMENT ON COLUMN dev.ord_order_approval.approval_level IS '审批层级';
COMMENT ON COLUMN dev.ord_order_approval.applicant_id IS '申请人ID';
COMMENT ON COLUMN dev.ord_order_approval.applicant_name IS '申请人姓名';
COMMENT ON COLUMN dev.ord_order_approval.apply_time IS '申请时间';
COMMENT ON COLUMN dev.ord_order_approval.apply_reason IS '申请原因';
COMMENT ON COLUMN dev.ord_order_approval.approver_id IS '审批人ID';
COMMENT ON COLUMN dev.ord_order_approval.approver_name IS '审批人姓名';
COMMENT ON COLUMN dev.ord_order_approval.approval_time IS '审批时间';
COMMENT ON COLUMN dev.ord_order_approval.approval_remark IS '审批备注';
COMMENT ON COLUMN dev.ord_order_approval.created_at IS '创建时间';
COMMENT ON COLUMN dev.ord_order_approval.created_by IS '创建人ID';
COMMENT ON COLUMN dev.ord_order_approval.updated_at IS '更新时间';
COMMENT ON COLUMN dev.ord_order_approval.updated_by IS '更新人ID';
COMMENT ON COLUMN dev.ord_order_approval.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN dev.ord_order_approval.version IS '乐观锁版本号';
