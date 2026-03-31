-- 初始化营销数据库Schema
-- 创建扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 创建Schema（如果不存在）
CREATE SCHEMA IF NOT EXISTS dev;

-- 设置搜索路径
SET search_path TO dev, public;

-- 添加注释
COMMENT ON SCHEMA dev IS '开发环境Schema';
