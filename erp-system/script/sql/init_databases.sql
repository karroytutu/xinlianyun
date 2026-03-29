-- =============================================
-- 鑫链云ERP系统 - 数据库初始化脚本
-- 创建日期: 2026-03-30
-- =============================================

-- 创建7个业务数据库（如果数据库已存在则跳过）
DO $$
BEGIN
    -- xly_erp_system_db
    IF NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_system_db') THEN
        CREATE DATABASE xly_erp_system_db OWNER postgres ENCODING 'UTF8' LC_COLLATE 'en_US.utf8' LC_CTYPE 'en_US.utf8' TEMPLATE template0;
    END IF;
    
    -- xly_erp_basics_db
    IF NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_basics_db') THEN
        CREATE DATABASE xly_erp_basics_db OWNER postgres ENCODING 'UTF8' LC_COLLATE 'en_US.utf8' LC_CTYPE 'en_US.utf8' TEMPLATE template0;
    END IF;
    
    -- xly_erp_crm_db
    IF NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_crm_db') THEN
        CREATE DATABASE xly_erp_crm_db OWNER postgres ENCODING 'UTF8' LC_COLLATE 'en_US.utf8' LC_CTYPE 'en_US.utf8' TEMPLATE template0;
    END IF;
    
    -- xly_erp_order_db
    IF NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_order_db') THEN
        CREATE DATABASE xly_erp_order_db OWNER postgres ENCODING 'UTF8' LC_COLLATE 'en_US.utf8' LC_CTYPE 'en_US.utf8' TEMPLATE template0;
    END IF;
    
    -- xly_erp_wms_db
    IF NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_wms_db') THEN
        CREATE DATABASE xly_erp_wms_db OWNER postgres ENCODING 'UTF8' LC_COLLATE 'en_US.utf8' LC_CTYPE 'en_US.utf8' TEMPLATE template0;
    END IF;
    
    -- xly_erp_finance_db
    IF NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_finance_db') THEN
        CREATE DATABASE xly_erp_finance_db OWNER postgres ENCODING 'UTF8' LC_COLLATE 'en_US.utf8' LC_CTYPE 'en_US.utf8' TEMPLATE template0;
    END IF;
    
    -- xly_erp_marketing_db
    IF NOT EXISTS (SELECT FROM pg_database WHERE datname = 'xly_erp_marketing_db') THEN
        CREATE DATABASE xly_erp_marketing_db OWNER postgres ENCODING 'UTF8' LC_COLLATE 'en_US.utf8' LC_CTYPE 'en_US.utf8' TEMPLATE template0;
    END IF;
END
$$;
