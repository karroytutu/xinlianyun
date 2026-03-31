-- 补充索引和约束优化

-- mkt_promotion 表额外索引
CREATE INDEX idx_promotion_status_time ON mkt_promotion (status, start_time, end_time);

-- mkt_coupon 表额外索引  
CREATE INDEX idx_coupon_status_time ON mkt_coupon (status, issue_start_time, issue_end_time);

-- mkt_coupon_record 表额外索引
CREATE INDEX idx_coupon_record_valid_time ON mkt_coupon_record (valid_start_time, valid_end_time);
CREATE INDEX idx_coupon_record_issued_at ON mkt_coupon_record (issued_at);

-- mkt_activity 表额外索引
CREATE INDEX idx_activity_status_time ON mkt_activity (status, start_time, end_time);
