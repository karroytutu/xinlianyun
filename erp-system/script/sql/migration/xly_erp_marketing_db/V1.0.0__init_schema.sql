-- =============================================
-- 鑫链云ERP系统 - 营销库
-- 数据库: xly_erp_marketing_db
-- 版本: V1.0.0
-- 说明: 初始化Schema和基础设置
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 确保dev schema存在
CREATE SCHEMA IF NOT EXISTS dev;

-- 安装扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 注释：Snowflake ID函数 next_id() 已在数据库初始化时创建
-- 后续业务表的迁移脚本将使用 V1.0.1, V1.0.2 等版本号
