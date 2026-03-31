-- =============================================
-- 鑫链云ERP系统 - 系统管理库
-- 数据库: xly_erp_system_db
-- 版本: V1.0.1
-- 说明: 创建用户表 sys_user
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT NOT NULL DEFAULT next_id(),
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    avatar VARCHAR(255),
    org_id BIGINT,
    org_name VARCHAR(100),
    status SMALLINT NOT NULL DEFAULT 1,
    last_login_at TIMESTAMP,
    last_login_ip VARCHAR(50),
    pwd_updated_at TIMESTAMP,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_sys_user PRIMARY KEY (id),
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_sys_user_org_id ON sys_user (org_id);
CREATE INDEX IF NOT EXISTS idx_sys_user_status ON sys_user (status);

-- 添加表注释
COMMENT ON TABLE sys_user IS '用户表';

-- 添加字段注释
COMMENT ON COLUMN sys_user.id IS '主键ID';
COMMENT ON COLUMN sys_user.username IS '用户名';
COMMENT ON COLUMN sys_user.password IS '密码（BCrypt加密）';
COMMENT ON COLUMN sys_user.real_name IS '真实姓名';
COMMENT ON COLUMN sys_user.phone IS '手机号';
COMMENT ON COLUMN sys_user.email IS '邮箱';
COMMENT ON COLUMN sys_user.avatar IS '头像URL';
COMMENT ON COLUMN sys_user.org_id IS '组织ID';
COMMENT ON COLUMN sys_user.org_name IS '组织名称';
COMMENT ON COLUMN sys_user.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN sys_user.last_login_at IS '最后登录时间';
COMMENT ON COLUMN sys_user.last_login_ip IS '最后登录IP';
COMMENT ON COLUMN sys_user.pwd_updated_at IS '密码更新时间';
COMMENT ON COLUMN sys_user.remark IS '备注';
COMMENT ON COLUMN sys_user.created_at IS '创建时间';
COMMENT ON COLUMN sys_user.created_by IS '创建人ID';
COMMENT ON COLUMN sys_user.updated_at IS '更新时间';
COMMENT ON COLUMN sys_user.updated_by IS '更新人ID';
COMMENT ON COLUMN sys_user.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN sys_user.version IS '乐观锁版本号';
