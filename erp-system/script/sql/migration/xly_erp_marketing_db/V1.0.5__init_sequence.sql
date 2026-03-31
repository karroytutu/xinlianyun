-- =============================================
-- 鑫链云ERP系统 - 营销数据库
-- 数据库: xly_erp_marketing_db
-- 版本: V1.0.5
-- 说明: 创建序列对象
-- =============================================

-- 设置search_path
SET search_path TO public;

-- 创建促销编号序列
CREATE SEQUENCE IF NOT EXISTS seq_promotion_no START 1 INCREMENT 1;

-- 创建优惠券模板编号序列
CREATE SEQUENCE IF NOT EXISTS seq_coupon_no START 1 INCREMENT 1;

-- 创建活动编号序列
CREATE SEQUENCE IF NOT EXISTS seq_activity_no START 1 INCREMENT 1;

-- 创建优惠券记录编号序列
CREATE SEQUENCE IF NOT EXISTS seq_coupon_record_no START 1 INCREMENT 1;
