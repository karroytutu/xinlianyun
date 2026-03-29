-- =============================================
-- 鑫链云ERP系统 - Schema和函数初始化
-- 需在每个业务数据库中执行
-- 创建日期: 2026-03-30
-- =============================================

-- 创建dev schema（开发环境使用）
CREATE SCHEMA IF NOT EXISTS dev;

-- =============================================
-- Snowflake ID 生成函数（public schema）
-- =============================================

-- 创建序列（用于Snowflake ID）
CREATE SEQUENCE IF NOT EXISTS public.id_sequence START WITH 1 INCREMENT BY 1 NO MINVALUE NO MAXVALUE CYCLE;

-- Snowflake ID 生成函数
CREATE OR REPLACE FUNCTION public.next_id(OUT result BIGINT) AS $$
DECLARE
    epoch BIGINT := 1704067200000; -- 2024-01-01 00:00:00 UTC
    seq_id BIGINT;
    now_millis BIGINT;
    shard_id INT := 1;
BEGIN
    SELECT nextval('public.id_sequence') % 4096 INTO seq_id;
    SELECT FLOOR(EXTRACT(EPOCH FROM clock_timestamp()) * 1000) INTO now_millis;
    result := (now_millis - epoch) << 22;
    result := result | (shard_id << 12);
    result := result | (seq_id);
END;
$$ LANGUAGE plpgsql;

-- =============================================
-- dev schema中也创建相同的函数和序列
-- =============================================

-- 创建序列
CREATE SEQUENCE IF NOT EXISTS dev.id_sequence START WITH 1 INCREMENT BY 1 NO MINVALUE NO MAXVALUE CYCLE;

-- Snowflake ID 生成函数
CREATE OR REPLACE FUNCTION dev.next_id(OUT result BIGINT) AS $$
DECLARE
    epoch BIGINT := 1704067200000;
    seq_id BIGINT;
    now_millis BIGINT;
    shard_id INT := 1;
BEGIN
    SELECT nextval('dev.id_sequence') % 4096 INTO seq_id;
    SELECT FLOOR(EXTRACT(EPOCH FROM clock_timestamp()) * 1000) INTO now_millis;
    result := (now_millis - epoch) << 22;
    result := result | (shard_id << 12);
    result := result | (seq_id);
END;
$$ LANGUAGE plpgsql;

-- =============================================
-- 授予权限
-- =============================================

-- 授予开发用户dev schema权限
GRANT USAGE ON SCHEMA dev TO xly_erp_dev;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA dev TO xly_erp_dev;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA dev TO xly_erp_dev;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA dev TO xly_erp_dev;
ALTER DEFAULT PRIVILEGES IN SCHEMA dev GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO xly_erp_dev;
ALTER DEFAULT PRIVILEGES IN SCHEMA dev GRANT USAGE, SELECT ON SEQUENCES TO xly_erp_dev;

-- 授予生产用户public schema权限
GRANT USAGE ON SCHEMA public TO xly_erp_prod;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO xly_erp_prod;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO xly_erp_prod;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO xly_erp_prod;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO xly_erp_prod;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO xly_erp_prod;

-- 授予只读用户权限
GRANT USAGE ON SCHEMA public TO xly_erp_readonly;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO xly_erp_readonly;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT ON TABLES TO xly_erp_readonly;
