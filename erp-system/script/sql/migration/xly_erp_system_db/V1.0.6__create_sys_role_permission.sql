-- =============================================
-- 鑫链云ERP系统 - 系统管理库
-- 数据库: xly_erp_system_db
-- 版本: V1.0.6
-- 说明: 创建角色权限关联表 sys_role_permission
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT NOT NULL DEFAULT next_id(),
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    CONSTRAINT pk_sys_role_permission PRIMARY KEY (id),
    CONSTRAINT uk_sys_role_permission UNIQUE (role_id, permission_id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_sys_role_permission_role_id ON sys_role_permission (role_id);
CREATE INDEX IF NOT EXISTS idx_sys_role_permission_permission_id ON sys_role_permission (permission_id);

-- 添加表注释
COMMENT ON TABLE sys_role_permission IS '角色权限关联表';

-- 添加字段注释
COMMENT ON COLUMN sys_role_permission.id IS '主键ID';
COMMENT ON COLUMN sys_role_permission.role_id IS '角色ID';
COMMENT ON COLUMN sys_role_permission.permission_id IS '权限ID';
COMMENT ON COLUMN sys_role_permission.created_at IS '创建时间';
COMMENT ON COLUMN sys_role_permission.created_by IS '创建人ID';
