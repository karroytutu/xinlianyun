-- =============================================
-- 鑫链云ERP系统 - 系统管理库
-- 数据库: xly_erp_system_db
-- 版本: V1.0.4
-- 说明: 创建菜单表 sys_menu
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建菜单表
CREATE TABLE IF NOT EXISTS sys_menu (
    id BIGINT NOT NULL DEFAULT next_id(),
    menu_name VARCHAR(50) NOT NULL,
    menu_code VARCHAR(50) NOT NULL,
    parent_id BIGINT,
    menu_type SMALLINT NOT NULL DEFAULT 1,
    path VARCHAR(255),
    component VARCHAR(255),
    icon VARCHAR(100),
    sort_order INT NOT NULL DEFAULT 0,
    visible SMALLINT NOT NULL DEFAULT 1,
    status SMALLINT NOT NULL DEFAULT 1,
    permission_code VARCHAR(100),
    is_external SMALLINT NOT NULL DEFAULT 0,
    is_cached SMALLINT NOT NULL DEFAULT 0,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_sys_menu PRIMARY KEY (id),
    CONSTRAINT uk_sys_menu_code UNIQUE (menu_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_sys_menu_parent_id ON sys_menu (parent_id);

-- 添加表注释
COMMENT ON TABLE sys_menu IS '菜单表';

-- 添加字段注释
COMMENT ON COLUMN sys_menu.id IS '主键ID';
COMMENT ON COLUMN sys_menu.menu_name IS '菜单名称';
COMMENT ON COLUMN sys_menu.menu_code IS '菜单编码';
COMMENT ON COLUMN sys_menu.parent_id IS '父菜单ID';
COMMENT ON COLUMN sys_menu.menu_type IS '菜单类型：1-目录 2-菜单 3-按钮';
COMMENT ON COLUMN sys_menu.path IS '路由路径';
COMMENT ON COLUMN sys_menu.component IS '组件路径';
COMMENT ON COLUMN sys_menu.icon IS '图标名称';
COMMENT ON COLUMN sys_menu.sort_order IS '排序号';
COMMENT ON COLUMN sys_menu.visible IS '是否可见：1-是 0-否';
COMMENT ON COLUMN sys_menu.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN sys_menu.permission_code IS '关联权限编码';
COMMENT ON COLUMN sys_menu.is_external IS '是否外链：1-是 0-否';
COMMENT ON COLUMN sys_menu.is_cached IS '是否缓存：1-是 0-否';
COMMENT ON COLUMN sys_menu.remark IS '备注';
COMMENT ON COLUMN sys_menu.created_at IS '创建时间';
COMMENT ON COLUMN sys_menu.created_by IS '创建人ID';
COMMENT ON COLUMN sys_menu.updated_at IS '更新时间';
COMMENT ON COLUMN sys_menu.updated_by IS '更新人ID';
COMMENT ON COLUMN sys_menu.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN sys_menu.version IS '乐观锁版本号';
