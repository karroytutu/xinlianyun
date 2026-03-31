-- =============================================
-- 鑫链云ERP系统 - 系统管理库
-- 数据库: xly_erp_system_db
-- 版本: V1.0.8
-- 说明: 初始化系统管理基础数据
-- =============================================

-- 设置search_path
SET search_path TO public;

-- =============================================
-- 1. 初始化角色数据
-- =============================================

-- 系统管理员角色
INSERT INTO sys_role (id, role_code, role_name, data_scope, sort_order, status, remark, created_at, is_deleted, version)
VALUES (next_id(), 'ADMIN', '系统管理员', 1, 1, 1, '拥有系统所有权限', CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (role_code) DO NOTHING;

-- 销售主管角色
INSERT INTO sys_role (id, role_code, role_name, data_scope, sort_order, status, remark, created_at, is_deleted, version)
VALUES (next_id(), 'SALES_MANAGER', '销售主管', 2, 2, 1, '管理本组织销售业务', CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (role_code) DO NOTHING;

-- 销售员角色
INSERT INTO sys_role (id, role_code, role_name, data_scope, sort_order, status, remark, created_at, is_deleted, version)
VALUES (next_id(), 'SALES', '销售员', 3, 3, 1, '负责客户开发和订单处理', CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (role_code) DO NOTHING;

-- 仓库主管角色
INSERT INTO sys_role (id, role_code, role_name, data_scope, sort_order, status, remark, created_at, is_deleted, version)
VALUES (next_id(), 'WAREHOUSE_MANAGER', '仓库主管', 2, 4, 1, '管理本组织仓储业务', CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (role_code) DO NOTHING;

-- 仓管员角色
INSERT INTO sys_role (id, role_code, role_name, data_scope, sort_order, status, remark, created_at, is_deleted, version)
VALUES (next_id(), 'WAREHOUSE', '仓管员', 2, 5, 1, '负责入库出库操作', CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (role_code) DO NOTHING;

-- 财务角色
INSERT INTO sys_role (id, role_code, role_name, data_scope, sort_order, status, remark, created_at, is_deleted, version)
VALUES (next_id(), 'FINANCE', '财务人员', 1, 6, 1, '负责财务结算和报表', CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (role_code) DO NOTHING;

-- =============================================
-- 2. 初始化管理员用户
-- =============================================

-- 插入管理员用户（密码：admin123，BCrypt加密）
-- 注意：如果用户已存在则跳过
INSERT INTO sys_user (id, username, password, real_name, status, remark, created_at, is_deleted, version)
SELECT next_id(), 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 1, '系统内置管理员账号', CURRENT_TIMESTAMP, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'admin');

-- =============================================
-- 3. 初始化系统管理模块菜单
-- =============================================

-- 系统管理目录
INSERT INTO sys_menu (id, menu_name, menu_code, parent_id, menu_type, path, component, icon, sort_order, visible, status, permission_code, is_external, is_cached, created_at, is_deleted, version)
VALUES (next_id(), '系统管理', 'system', NULL, 1, '/system', NULL, 'SettingOutlined', 100, 1, 1, NULL, 0, 0, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (menu_code) DO NOTHING;

-- 用户管理菜单
INSERT INTO sys_menu (id, menu_name, menu_code, parent_id, menu_type, path, component, icon, sort_order, visible, status, permission_code, is_external, is_cached, created_at, is_deleted, version)
VALUES (next_id(), '用户管理', 'system_user', (SELECT id FROM sys_menu WHERE menu_code = 'system'), 2, '/system/user', 'system/user/index', 'UserOutlined', 1, 1, 1, 'system:user:list', 0, 0, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (menu_code) DO NOTHING;

-- 角色管理菜单
INSERT INTO sys_menu (id, menu_name, menu_code, parent_id, menu_type, path, component, icon, sort_order, visible, status, permission_code, is_external, is_cached, created_at, is_deleted, version)
VALUES (next_id(), '角色管理', 'system_role', (SELECT id FROM sys_menu WHERE menu_code = 'system'), 2, '/system/role', 'system/role/index', 'TeamOutlined', 2, 1, 1, 'system:role:list', 0, 0, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (menu_code) DO NOTHING;

-- 菜单管理菜单
INSERT INTO sys_menu (id, menu_name, menu_code, parent_id, menu_type, path, component, icon, sort_order, visible, status, permission_code, is_external, is_cached, created_at, is_deleted, version)
VALUES (next_id(), '菜单管理', 'system_menu', (SELECT id FROM sys_menu WHERE menu_code = 'system'), 2, '/system/menu', 'system/menu/index', 'MenuOutlined', 3, 1, 1, 'system:menu:list', 0, 0, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (menu_code) DO NOTHING;

-- 操作日志菜单
INSERT INTO sys_menu (id, menu_name, menu_code, parent_id, menu_type, path, component, icon, sort_order, visible, status, permission_code, is_external, is_cached, created_at, is_deleted, version)
VALUES (next_id(), '操作日志', 'system_log', (SELECT id FROM sys_menu WHERE menu_code = 'system'), 2, '/system/log', 'system/log/index', 'FileTextOutlined', 4, 1, 1, 'system:log:list', 0, 0, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (menu_code) DO NOTHING;

-- =============================================
-- 4. 初始化系统管理权限
-- =============================================

-- 用户管理权限
INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:user:list', '用户列表', 1, NULL, (SELECT id FROM sys_menu WHERE menu_code = 'system_user'), NULL, 1, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:user:create', '新增用户', 2, (SELECT id FROM sys_permission WHERE permission_code = 'system:user:list'), (SELECT id FROM sys_menu WHERE menu_code = 'system_user'), 'POST:/api/system/users', 2, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:user:update', '修改用户', 2, (SELECT id FROM sys_permission WHERE permission_code = 'system:user:list'), (SELECT id FROM sys_menu WHERE menu_code = 'system_user'), 'PUT:/api/system/users/{id}', 3, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:user:delete', '删除用户', 2, (SELECT id FROM sys_permission WHERE permission_code = 'system:user:list'), (SELECT id FROM sys_menu WHERE menu_code = 'system_user'), 'DELETE:/api/system/users/{id}', 4, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

-- 角色管理权限
INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:role:list', '角色列表', 1, NULL, (SELECT id FROM sys_menu WHERE menu_code = 'system_role'), NULL, 1, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:role:create', '新增角色', 2, (SELECT id FROM sys_permission WHERE permission_code = 'system:role:list'), (SELECT id FROM sys_menu WHERE menu_code = 'system_role'), 'POST:/api/system/roles', 2, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:role:update', '修改角色', 2, (SELECT id FROM sys_permission WHERE permission_code = 'system:role:list'), (SELECT id FROM sys_menu WHERE menu_code = 'system_role'), 'PUT:/api/system/roles/{id}', 3, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:role:delete', '删除角色', 2, (SELECT id FROM sys_permission WHERE permission_code = 'system:role:list'), (SELECT id FROM sys_menu WHERE menu_code = 'system_role'), 'DELETE:/api/system/roles/{id}', 4, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:role:assign-perm', '分配权限', 2, (SELECT id FROM sys_permission WHERE permission_code = 'system:role:list'), (SELECT id FROM sys_menu WHERE menu_code = 'system_role'), 'POST:/api/system/roles/{id}/permissions', 5, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

-- 菜单管理权限
INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:menu:list', '菜单列表', 1, NULL, (SELECT id FROM sys_menu WHERE menu_code = 'system_menu'), NULL, 1, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:menu:create', '新增菜单', 2, (SELECT id FROM sys_permission WHERE permission_code = 'system:menu:list'), (SELECT id FROM sys_menu WHERE menu_code = 'system_menu'), 'POST:/api/system/menus', 2, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:menu:update', '修改菜单', 2, (SELECT id FROM sys_permission WHERE permission_code = 'system:menu:list'), (SELECT id FROM sys_menu WHERE menu_code = 'system_menu'), 'PUT:/api/system/menus/{id}', 3, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:menu:delete', '删除菜单', 2, (SELECT id FROM sys_permission WHERE permission_code = 'system:menu:list'), (SELECT id FROM sys_menu WHERE menu_code = 'system_menu'), 'DELETE:/api/system/menus/{id}', 4, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

-- 操作日志权限
INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, parent_id, menu_id, api_path, sort_order, status, created_at, is_deleted, version)
VALUES (next_id(), 'system:log:list', '日志列表', 1, NULL, (SELECT id FROM sys_menu WHERE menu_code = 'system_log'), NULL, 1, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (permission_code) DO NOTHING;

-- =============================================
-- 5. 关联管理员用户与ADMIN角色
-- =============================================

INSERT INTO sys_user_role (id, user_id, role_id, created_at)
SELECT next_id(), u.id, r.id, CURRENT_TIMESTAMP
FROM sys_user u, sys_role r
WHERE u.username = 'admin' AND r.role_code = 'ADMIN'
AND NOT EXISTS (SELECT 1 FROM sys_user_role ur WHERE ur.user_id = u.id AND ur.role_id = r.id);

-- =============================================
-- 6. 为ADMIN角色分配所有系统管理权限
-- =============================================

INSERT INTO sys_role_permission (id, role_id, permission_id, created_at)
SELECT next_id(), r.id, p.id, CURRENT_TIMESTAMP
FROM sys_role r, sys_permission p
WHERE r.role_code = 'ADMIN' AND p.permission_code LIKE 'system:%'
AND NOT EXISTS (SELECT 1 FROM sys_role_permission rp WHERE rp.role_id = r.id AND rp.permission_id = p.id);
