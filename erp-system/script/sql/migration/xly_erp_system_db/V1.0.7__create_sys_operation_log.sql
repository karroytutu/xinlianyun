-- =============================================
-- 鑫链云ERP系统 - 系统管理库
-- 数据库: xly_erp_system_db
-- 版本: V1.0.7
-- 说明: 创建操作日志表 sys_operation_log
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id BIGINT NOT NULL DEFAULT next_id(),
    trace_id VARCHAR(64),
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    operation_type VARCHAR(50) NOT NULL,
    operation_desc VARCHAR(255),
    request_method VARCHAR(10),
    request_url VARCHAR(500),
    request_params TEXT,
    response_result TEXT,
    ip VARCHAR(50),
    user_agent VARCHAR(500),
    execute_time BIGINT,
    status SMALLINT NOT NULL DEFAULT 1,
    error_msg TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_sys_operation_log PRIMARY KEY (id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_sys_operation_log_user_id ON sys_operation_log (user_id);
CREATE INDEX IF NOT EXISTS idx_sys_operation_log_trace_id ON sys_operation_log (trace_id);
CREATE INDEX IF NOT EXISTS idx_sys_operation_log_created_at ON sys_operation_log (created_at);
CREATE INDEX IF NOT EXISTS idx_sys_operation_log_operation_type ON sys_operation_log (operation_type);

-- 添加表注释
COMMENT ON TABLE sys_operation_log IS '操作日志表';

-- 添加字段注释
COMMENT ON COLUMN sys_operation_log.id IS '主键ID';
COMMENT ON COLUMN sys_operation_log.trace_id IS '链路追踪ID';
COMMENT ON COLUMN sys_operation_log.user_id IS '操作用户ID';
COMMENT ON COLUMN sys_operation_log.username IS '操作用户名';
COMMENT ON COLUMN sys_operation_log.operation_type IS '操作类型';
COMMENT ON COLUMN sys_operation_log.operation_desc IS '操作描述';
COMMENT ON COLUMN sys_operation_log.request_method IS '请求方法';
COMMENT ON COLUMN sys_operation_log.request_url IS '请求URL';
COMMENT ON COLUMN sys_operation_log.request_params IS '请求参数';
COMMENT ON COLUMN sys_operation_log.response_result IS '响应结果';
COMMENT ON COLUMN sys_operation_log.ip IS '操作IP';
COMMENT ON COLUMN sys_operation_log.user_agent IS '用户代理';
COMMENT ON COLUMN sys_operation_log.execute_time IS '执行时长（毫秒）';
COMMENT ON COLUMN sys_operation_log.status IS '操作状态：1-成功 0-失败';
COMMENT ON COLUMN sys_operation_log.error_msg IS '错误信息';
COMMENT ON COLUMN sys_operation_log.created_at IS '创建时间';
