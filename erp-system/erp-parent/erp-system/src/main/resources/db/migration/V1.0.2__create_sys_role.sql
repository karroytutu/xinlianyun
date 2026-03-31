-- =============================================
-- 鑫链云ERP系统 - 系统管理库
-- 数据库: xly_erp_system_db
-- 版本: V1.0.2
-- 说明: 创建角色表 sys_role
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT NOT NULL DEFAULT next_id(),
    role_code VARCHAR(50) NOT NULL,
    role_name VARCHAR(50) NOT NULL,
    data_scope SMALLINT NOT NULL DEFAULT 1,
    sort_order INT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_sys_role PRIMARY KEY (id),
    CONSTRAINT uk_sys_role_code UNIQUE (role_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_sys_role_status ON sys_role (status);

-- 添加表注释
COMMENT ON TABLE sys_role IS '角色表';

-- 添加字段注释
COMMENT ON COLUMN sys_role.id IS '主键ID';
COMMENT ON COLUMN sys_role.role_code IS '角色编码';
COMMENT ON COLUMN sys_role.role_name IS '角色名称';
COMMENT ON COLUMN sys_role.data_scope IS '数据权限：1-全部 2-本组织 3-本人';
COMMENT ON COLUMN sys_role.sort_order IS '排序号';
COMMENT ON COLUMN sys_role.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN sys_role.remark IS '备注';
COMMENT ON COLUMN sys_role.created_at IS '创建时间';
COMMENT ON COLUMN sys_role.created_by IS '创建人ID';
COMMENT ON COLUMN sys_role.updated_at IS '更新时间';
COMMENT ON COLUMN sys_role.updated_by IS '更新人ID';
COMMENT ON COLUMN sys_role.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN sys_role.version IS '乐观锁版本号';
