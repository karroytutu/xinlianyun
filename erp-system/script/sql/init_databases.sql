-- =============================================
-- 鑫链云ERP系统 - 数据库初始化脚本
-- 创建日期: 2026-03-30
-- =============================================

-- 创建7个业务数据库（使用条件判断避免重复创建报错）
-- 注意：CREATE DATABASE 不能在事务块中执行

-- xly_erp_system_db
SELECT 'CREATE DATABASE xly_erp_system_db OWNER postgres ENCODING UTF8 TEMPLATE template0'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_system_db')\gexec

-- xly_erp_basics_db
SELECT 'CREATE DATABASE xly_erp_basics_db OWNER postgres ENCODING UTF8 TEMPLATE template0'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_basics_db')\gexec

-- xly_erp_crm_db
SELECT 'CREATE DATABASE xly_erp_crm_db OWNER postgres ENCODING UTF8 TEMPLATE template0'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_crm_db')\gexec

-- xly_erp_order_db
SELECT 'CREATE DATABASE xly_erp_order_db OWNER postgres ENCODING UTF8 TEMPLATE template0'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_order_db')\gexec

-- xly_erp_wms_db
SELECT 'CREATE DATABASE xly_erp_wms_db OWNER postgres ENCODING UTF8 TEMPLATE template0'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_wms_db')\gexec

-- xly_erp_finance_db
SELECT 'CREATE DATABASE xly_erp_finance_db OWNER postgres ENCODING UTF8 TEMPLATE template0'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_finance_db')\gexec

-- xly_erp_marketing_db
SELECT 'CREATE DATABASE xly_erp_marketing_db OWNER postgres ENCODING UTF8 TEMPLATE template0'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_marketing_db')\gexec
