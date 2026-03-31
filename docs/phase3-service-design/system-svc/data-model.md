# system-svc 数据模型设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统系统管理模块

---

## 1. 数据库概述

### 1.1 数据库信息

| 项目 | 值 |
|------|------|
| 数据库名 | xly_erp_system_db |
| Schema | public（生产）/ dev（开发） |
| 表数量 | 7张 |
| ORM框架 | MyBatis-Plus |

### 1.2 表清单

| 序号 | 表名 | 中文名称 | 说明 |
|------|------|----------|------|
| 1 | sys_user | 用户表 | 系统用户信息 |
| 2 | sys_role | 角色表 | 角色定义 |
| 3 | sys_permission | 权限表 | 权限资源定义 |
| 4 | sys_menu | 菜单表 | 动态菜单配置 |
| 5 | sys_user_role | 用户角色关联表 | 用户-角色多对多 |
| 6 | sys_role_permission | 角色权限关联表 | 角色-权限多对多 |
| 7 | sys_operation_log | 操作日志表 | 操作审计日志 |

### 1.3 表关系图

```
┌──────────────┐         ┌──────────────┐         ┌──────────────┐
│   sys_user   │────────▶│ sys_user_role│◀────────│   sys_role   │
└──────────────┘         └──────────────┘         └──────┬───────┘
                                                        │
                                                        ▼
                         ┌──────────────────┐   ┌──────────────┐
                         │ sys_role_permission│◀──│ sys_permission│
                         └──────────────────┘   └──────────────┘
                                                        │
                                                        ▼
                         ┌──────────────┐        ┌──────────────┐
                         │   sys_menu   │◀───────│ sys_permission│
                         └──────────────┘        └──────────────┘

┌──────────────┐
│sys_operation_log│
└──────────────┘
```

---

## 2. 公共字段规范

所有业务表继承 `BaseEntity`，包含以下公共字段：

| 字段名 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| id | BIGINT | Snowflake ID | 主键 |
| created_at | TIMESTAMP | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | NULL | 创建人ID |
| updated_at | TIMESTAMP | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | NULL | 更新人ID |
| is_deleted | SMALLINT | 0 | 删除标记(0/1) |
| version | BIGINT | 0 | 乐观锁版本号 |

---

## 3. 表结构定义

### 3.1 sys_user 用户表

**表说明**：存储系统用户基本信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| username | VARCHAR(50) | NO | - | 用户名，唯一 |
| password | VARCHAR(255) | NO | - | 密码（BCrypt加密） |
| real_name | VARCHAR(50) | NO | - | 真实姓名 |
| phone | VARCHAR(20) | YES | NULL | 手机号 |
| email | VARCHAR(100) | YES | NULL | 邮箱 |
| avatar | VARCHAR(255) | YES | NULL | 头像URL |
| org_id | BIGINT | YES | NULL | 组织ID（关联basics-svc组织） |
| org_name | VARCHAR(100) | YES | NULL | 组织名称（冗余字段） |
| status | SMALLINT | NO | 1 | 状态：1-启用 0-禁用 |
| last_login_at | TIMESTAMP | YES | NULL | 最后登录时间 |
| last_login_ip | VARCHAR(50) | YES | NULL | 最后登录IP |
| pwd_updated_at | TIMESTAMP | YES | NULL | 密码更新时间 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_sys_user | PRIMARY | id | 主键索引 |
| uk_sys_user_username | UNIQUE | username | 用户名唯一索引 |
| idx_sys_user_org_id | INDEX | org_id | 组织ID索引 |
| idx_sys_user_status | INDEX | status | 状态索引 |

---

### 3.2 sys_role 角色表

**表说明**：定义系统角色。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| role_code | VARCHAR(50) | NO | - | 角色编码，唯一 |
| role_name | VARCHAR(50) | NO | - | 角色名称 |
| data_scope | SMALLINT | NO | 1 | 数据权限：1-全部 2-本组织 3-本人 |
| sort_order | INT | NO | 0 | 排序号 |
| status | SMALLINT | NO | 1 | 状态：1-启用 0-禁用 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_sys_role | PRIMARY | id | 主键索引 |
| uk_sys_role_code | UNIQUE | role_code | 角色编码唯一索引 |
| idx_sys_role_status | INDEX | status | 状态索引 |

**数据权限枚举**：

| 值 | 说明 | 适用场景 |
|----|------|----------|
| 1 | 全部数据 | 管理员、财务 |
| 2 | 本组织数据 | 仓库主管、销售主管 |
| 3 | 本人数据 | 销售员、普通员工 |

---

### 3.3 sys_permission 权限表

**表说明**：定义系统权限资源。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| permission_code | VARCHAR(100) | NO | - | 权限编码，唯一 |
| permission_name | VARCHAR(100) | NO | - | 权限名称 |
| permission_type | SMALLINT | NO | 1 | 权限类型：1-菜单 2-按钮 3-API |
| parent_id | BIGINT | YES | NULL | 父权限ID |
| menu_id | BIGINT | YES | NULL | 关联菜单ID |
| api_path | VARCHAR(255) | YES | NULL | API路径（权限类型为API时） |
| sort_order | INT | NO | 0 | 排序号 |
| status | SMALLINT | NO | 1 | 状态：1-启用 0-禁用 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_sys_permission | PRIMARY | id | 主键索引 |
| uk_sys_permission_code | UNIQUE | permission_code | 权限编码唯一索引 |
| idx_sys_permission_parent_id | INDEX | parent_id | 父权限ID索引 |
| idx_sys_permission_menu_id | INDEX | menu_id | 菜单ID索引 |

**权限类型枚举**：

| 值 | 说明 | 示例 |
|----|------|------|
| 1 | 菜单权限 | order:view（订单查看） |
| 2 | 按钮权限 | order:create（订单创建） |
| 3 | API权限 | POST:/api/orders（订单创建API） |

---

### 3.4 sys_menu 菜单表

**表说明**：定义系统菜单和路由配置。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| menu_name | VARCHAR(50) | NO | - | 菜单名称 |
| menu_code | VARCHAR(50) | NO | - | 菜单编码，唯一 |
| parent_id | BIGINT | YES | NULL | 父菜单ID |
| menu_type | SMALLINT | NO | 1 | 菜单类型：1-目录 2-菜单 3-按钮 |
| path | VARCHAR(255) | YES | NULL | 路由路径 |
| component | VARCHAR(255) | YES | NULL | 组件路径 |
| icon | VARCHAR(100) | YES | NULL | 图标名称 |
| sort_order | INT | NO | 0 | 排序号 |
| visible | SMALLINT | NO | 1 | 是否可见：1-是 0-否 |
| status | SMALLINT | NO | 1 | 状态：1-启用 0-禁用 |
| permission_code | VARCHAR(100) | YES | NULL | 关联权限编码 |
| is_external | SMALLINT | NO | 0 | 是否外链：1-是 0-否 |
| is_cached | SMALLINT | NO | 0 | 是否缓存：1-是 0-否 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_sys_menu | PRIMARY | id | 主键索引 |
| uk_sys_menu_code | UNIQUE | menu_code | 菜单编码唯一索引 |
| idx_sys_menu_parent_id | INDEX | parent_id | 父菜单ID索引 |

**菜单类型枚举**：

| 值 | 说明 | 示例 |
|----|------|------|
| 1 | 目录 | 系统管理（包含多个菜单） |
| 2 | 菜单 | 用户管理（具体页面） |
| 3 | 按钮 | 新增用户（页面内按钮） |

---

### 3.5 sys_user_role 用户角色关联表

**表说明**：用户与角色的多对多关联关系。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| user_id | BIGINT | NO | - | 用户ID |
| role_id | BIGINT | NO | - | 角色ID |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_sys_user_role | PRIMARY | id | 主键索引 |
| uk_sys_user_role | UNIQUE | user_id, role_id | 用户角色唯一索引 |
| idx_sys_user_role_user_id | INDEX | user_id | 用户ID索引 |
| idx_sys_user_role_role_id | INDEX | role_id | 角色ID索引 |

---

### 3.6 sys_role_permission 角色权限关联表

**表说明**：角色与权限的多对多关联关系。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| role_id | BIGINT | NO | - | 角色ID |
| permission_id | BIGINT | NO | - | 权限ID |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_sys_role_permission | PRIMARY | id | 主键索引 |
| uk_sys_role_permission | UNIQUE | role_id, permission_id | 角色权限唯一索引 |
| idx_sys_role_permission_role_id | INDEX | role_id | 角色ID索引 |
| idx_sys_role_permission_permission_id | INDEX | permission_id | 权限ID索引 |

---

### 3.7 sys_operation_log 操作日志表

**表说明**：记录用户操作日志，用于审计追踪。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| trace_id | VARCHAR(64) | YES | NULL | 链路追踪ID |
| user_id | BIGINT | NO | - | 操作用户ID |
| username | VARCHAR(50) | YES | NULL | 操作用户名 |
| operation_type | VARCHAR(50) | NO | - | 操作类型 |
| operation_desc | VARCHAR(255) | YES | NULL | 操作描述 |
| request_method | VARCHAR(10) | YES | NULL | 请求方法（GET/POST/PUT/DELETE） |
| request_url | VARCHAR(500) | YES | NULL | 请求URL |
| request_params | TEXT | YES | NULL | 请求参数 |
| response_result | TEXT | YES | NULL | 响应结果 |
| ip | VARCHAR(50) | YES | NULL | 操作IP |
| user_agent | VARCHAR(500) | YES | NULL | 用户代理 |
| execute_time | BIGINT | YES | NULL | 执行时长（毫秒） |
| status | SMALLINT | NO | 1 | 操作状态：1-成功 0-失败 |
| error_msg | TEXT | YES | NULL | 错误信息 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_sys_operation_log | PRIMARY | id | 主键索引 |
| idx_sys_operation_log_user_id | INDEX | user_id | 用户ID索引 |
| idx_sys_operation_log_trace_id | INDEX | trace_id | 链路追踪ID索引 |
| idx_sys_operation_log_created_at | INDEX | created_at | 创建时间索引 |
| idx_sys_operation_log_operation_type | INDEX | operation_type | 操作类型索引 |

**操作类型枚举**：

| 操作类型 | 说明 |
|----------|------|
| LOGIN | 登录 |
| LOGOUT | 登出 |
| CREATE | 新增 |
| UPDATE | 修改 |
| DELETE | 删除 |
| EXPORT | 导出 |
| IMPORT | 导入 |

---

## 4. DDL脚本

### 4.1 创建表语句

```sql
-- ============================================
-- 系统管理服务表结构
-- 数据库：xly_erp_system_db
-- 创建日期：2026-03-30
-- ============================================

-- 1. 用户表
CREATE TABLE sys_user (
    id BIGINT NOT NULL,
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

CREATE INDEX idx_sys_user_org_id ON sys_user (org_id);
CREATE INDEX idx_sys_user_status ON sys_user (status);

COMMENT ON TABLE sys_user IS '用户表';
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

-- 2. 角色表
CREATE TABLE sys_role (
    id BIGINT NOT NULL,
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

CREATE INDEX idx_sys_role_status ON sys_role (status);

COMMENT ON TABLE sys_role IS '角色表';
COMMENT ON COLUMN sys_role.role_code IS '角色编码';
COMMENT ON COLUMN sys_role.role_name IS '角色名称';
COMMENT ON COLUMN sys_role.data_scope IS '数据权限：1-全部 2-本组织 3-本人';
COMMENT ON COLUMN sys_role.sort_order IS '排序号';
COMMENT ON COLUMN sys_role.status IS '状态：1-启用 0-禁用';

-- 3. 权限表
CREATE TABLE sys_permission (
    id BIGINT NOT NULL,
    permission_code VARCHAR(100) NOT NULL,
    permission_name VARCHAR(100) NOT NULL,
    permission_type SMALLINT NOT NULL DEFAULT 1,
    parent_id BIGINT,
    menu_id BIGINT,
    api_path VARCHAR(255),
    sort_order INT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_sys_permission PRIMARY KEY (id),
    CONSTRAINT uk_sys_permission_code UNIQUE (permission_code)
);

CREATE INDEX idx_sys_permission_parent_id ON sys_permission (parent_id);
CREATE INDEX idx_sys_permission_menu_id ON sys_permission (menu_id);

COMMENT ON TABLE sys_permission IS '权限表';
COMMENT ON COLUMN sys_permission.permission_code IS '权限编码';
COMMENT ON COLUMN sys_permission.permission_name IS '权限名称';
COMMENT ON COLUMN sys_permission.permission_type IS '权限类型：1-菜单 2-按钮 3-API';
COMMENT ON COLUMN sys_permission.parent_id IS '父权限ID';
COMMENT ON COLUMN sys_permission.menu_id IS '关联菜单ID';
COMMENT ON COLUMN sys_permission.api_path IS 'API路径';
COMMENT ON COLUMN sys_permission.sort_order IS '排序号';
COMMENT ON COLUMN sys_permission.status IS '状态：1-启用 0-禁用';

-- 4. 菜单表
CREATE TABLE sys_menu (
    id BIGINT NOT NULL,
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

CREATE INDEX idx_sys_menu_parent_id ON sys_menu (parent_id);

COMMENT ON TABLE sys_menu IS '菜单表';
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

-- 5. 用户角色关联表
CREATE TABLE sys_user_role (
    id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    CONSTRAINT pk_sys_user_role PRIMARY KEY (id),
    CONSTRAINT uk_sys_user_role UNIQUE (user_id, role_id)
);

CREATE INDEX idx_sys_user_role_user_id ON sys_user_role (user_id);
CREATE INDEX idx_sys_user_role_role_id ON sys_user_role (role_id);

COMMENT ON TABLE sys_user_role IS '用户角色关联表';
COMMENT ON COLUMN sys_user_role.user_id IS '用户ID';
COMMENT ON COLUMN sys_user_role.role_id IS '角色ID';

-- 6. 角色权限关联表
CREATE TABLE sys_role_permission (
    id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    CONSTRAINT pk_sys_role_permission PRIMARY KEY (id),
    CONSTRAINT uk_sys_role_permission UNIQUE (role_id, permission_id)
);

CREATE INDEX idx_sys_role_permission_role_id ON sys_role_permission (role_id);
CREATE INDEX idx_sys_role_permission_permission_id ON sys_role_permission (permission_id);

COMMENT ON TABLE sys_role_permission IS '角色权限关联表';
COMMENT ON COLUMN sys_role_permission.role_id IS '角色ID';
COMMENT ON COLUMN sys_role_permission.permission_id IS '权限ID';

-- 7. 操作日志表
CREATE TABLE sys_operation_log (
    id BIGINT NOT NULL,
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

CREATE INDEX idx_sys_operation_log_user_id ON sys_operation_log (user_id);
CREATE INDEX idx_sys_operation_log_trace_id ON sys_operation_log (trace_id);
CREATE INDEX idx_sys_operation_log_created_at ON sys_operation_log (created_at);
CREATE INDEX idx_sys_operation_log_operation_type ON sys_operation_log (operation_type);

COMMENT ON TABLE sys_operation_log IS '操作日志表';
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
```

---

## 5. 初始数据

### 5.1 初始角色

```sql
-- 初始化角色数据
INSERT INTO sys_role (id, role_code, role_name, data_scope, sort_order, status, created_at, is_deleted, version) VALUES
(1, 'ADMIN', '系统管理员', 1, 1, 1, CURRENT_TIMESTAMP, 0, 0),
(2, 'SALES_MANAGER', '销售主管', 2, 2, 1, CURRENT_TIMESTAMP, 0, 0),
(3, 'SALES', '销售员', 3, 3, 1, CURRENT_TIMESTAMP, 0, 0),
(4, 'WAREHOUSE_MANAGER', '仓库主管', 2, 4, 1, CURRENT_TIMESTAMP, 0, 0),
(5, 'WAREHOUSE', '仓管员', 2, 5, 1, CURRENT_TIMESTAMP, 0, 0),
(6, 'FINANCE', '财务', 1, 6, 1, CURRENT_TIMESTAMP, 0, 0);
```

### 5.2 初始管理员

```sql
-- 初始化管理员用户（密码：admin123，BCrypt加密）
INSERT INTO sys_user (id, username, password, real_name, status, created_at, is_deleted, version) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 1, CURRENT_TIMESTAMP, 0, 0);

-- 关联管理员角色
INSERT INTO sys_user_role (id, user_id, role_id, created_at) VALUES
(1, 1, 1, CURRENT_TIMESTAMP);
```

---

## 6. 实体类定义

### 6.1 UserEntity

```java
package com.fmc.erp.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class UserEntity extends BaseEntity {

    /** 用户名 */
    private String username;

    /** 密码（BCrypt加密） */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像URL */
    private String avatar;

    /** 组织ID */
    private Long orgId;

    /** 组织名称 */
    private String orgName;

    /** 状态：1-启用 0-禁用 */
    private Integer status;

    /** 最后登录时间 */
    private LocalDateTime lastLoginAt;

    /** 最后登录IP */
    private String lastLoginIp;

    /** 密码更新时间 */
    private LocalDateTime pwdUpdatedAt;

    /** 备注 */
    private String remark;
}
```

### 6.2 RoleEntity

```java
package com.fmc.erp.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class RoleEntity extends BaseEntity {

    /** 角色编码 */
    private String roleCode;

    /** 角色名称 */
    private String roleName;

    /** 数据权限：1-全部 2-本组织 3-本人 */
    private Integer dataScope;

    /** 排序号 */
    private Integer sortOrder;

    /** 状态：1-启用 0-禁用 */
    private Integer status;

    /** 备注 */
    private String remark;
}
```

---

## 7. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
