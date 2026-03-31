-- =============================================
-- 鑫链云ERP系统 - 基础资料库
-- 数据库: xly_erp_basics_db
-- 版本: V1.0.1
-- 说明: 创建组织架构表 mst_organization
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建组织架构表
CREATE TABLE IF NOT EXISTS mst_organization (
    id BIGINT NOT NULL DEFAULT next_id(),
    org_code VARCHAR(50) NOT NULL,
    org_name VARCHAR(100) NOT NULL,
    org_type SMALLINT NOT NULL DEFAULT 1,
    parent_id BIGINT DEFAULT NULL,
    parent_path VARCHAR(500) DEFAULT NULL,
    level INT NOT NULL DEFAULT 1,
    leader_id BIGINT DEFAULT NULL,
    leader_name VARCHAR(50) DEFAULT NULL,
    phone VARCHAR(20) DEFAULT NULL,
    email VARCHAR(100) DEFAULT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_organization PRIMARY KEY (id),
    CONSTRAINT uk_mst_organization_code UNIQUE (org_code)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_mst_organization_parent_id ON mst_organization (parent_id);
CREATE INDEX IF NOT EXISTS idx_mst_organization_status ON mst_organization (status);

-- 添加表注释
COMMENT ON TABLE mst_organization IS '组织架构表';

-- 添加字段注释
COMMENT ON COLUMN mst_organization.id IS '主键ID';
COMMENT ON COLUMN mst_organization.org_code IS '组织编码';
COMMENT ON COLUMN mst_organization.org_name IS '组织名称';
COMMENT ON COLUMN mst_organization.org_type IS '组织类型：1-公司 2-部门 3-小组';
COMMENT ON COLUMN mst_organization.parent_id IS '父组织ID';
COMMENT ON COLUMN mst_organization.parent_path IS '父级路径（如：/1/2/3）';
COMMENT ON COLUMN mst_organization.level IS '层级深度';
COMMENT ON COLUMN mst_organization.leader_id IS '负责人ID';
COMMENT ON COLUMN mst_organization.leader_name IS '负责人姓名';
COMMENT ON COLUMN mst_organization.phone IS '联系电话';
COMMENT ON COLUMN mst_organization.email IS '邮箱';
COMMENT ON COLUMN mst_organization.sort_order IS '排序号';
COMMENT ON COLUMN mst_organization.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_organization.remark IS '备注';
COMMENT ON COLUMN mst_organization.created_at IS '创建时间';
COMMENT ON COLUMN mst_organization.created_by IS '创建人ID';
COMMENT ON COLUMN mst_organization.updated_at IS '更新时间';
COMMENT ON COLUMN mst_organization.updated_by IS '更新人ID';
COMMENT ON COLUMN mst_organization.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN mst_organization.version IS '乐观锁版本号';
