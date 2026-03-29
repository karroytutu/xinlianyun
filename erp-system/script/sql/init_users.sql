-- =============================================
-- 鑫链云ERP系统 - 数据库用户创建脚本
-- 创建日期: 2026-03-30
-- =============================================

-- 创建开发环境用户（如果不存在）
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'xly_erp_dev') THEN
        CREATE USER xly_erp_dev WITH PASSWORD 'xly_erp_dev_2026';
    END IF;
END
$$;

-- 创建生产环境用户（如果不存在）
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'xly_erp_prod') THEN
        CREATE USER xly_erp_prod WITH PASSWORD 'xly_erp_prod_2026';
    END IF;
END
$$;

-- 创建只读用户（如果不存在）
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'xly_erp_readonly') THEN
        CREATE USER xly_erp_readonly WITH PASSWORD 'xly_erp_readonly_2026';
    END IF;
END
$$;

-- 创建管理员用户（如果不存在）
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'xly_erp_admin') THEN
        CREATE USER xly_erp_admin WITH PASSWORD 'xly_erp_admin_2026' SUPERUSER;
    END IF;
END
$$;
