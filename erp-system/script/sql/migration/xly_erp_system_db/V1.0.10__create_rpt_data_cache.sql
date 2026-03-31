-- ============================================
-- 报表数据缓存表
-- ============================================
CREATE TABLE IF NOT EXISTS rpt_data_cache (
    id                  BIGINT          NOT NULL,
    template_id         BIGINT          NOT NULL,
    cache_key           VARCHAR(200)    NOT NULL,
    cache_data          JSONB           NOT NULL,
    data_count          INT             NOT NULL DEFAULT 0,
    data_size_bytes     BIGINT,
    cache_time          TIMESTAMP       NOT NULL,
    expire_time         TIMESTAMP       NOT NULL,
    is_valid            SMALLINT        NOT NULL DEFAULT 1,
    error_message       TEXT,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT pk_rpt_data_cache PRIMARY KEY (id)
);

-- 创建索引
CREATE INDEX idx_template_cache_key ON rpt_data_cache(template_id, cache_key);
CREATE INDEX idx_expire_time ON rpt_data_cache(expire_time);
CREATE INDEX idx_is_valid ON rpt_data_cache(is_valid);

-- 添加注释
COMMENT ON TABLE rpt_data_cache IS '报表数据缓存表';
COMMENT ON COLUMN rpt_data_cache.id IS '主键';
COMMENT ON COLUMN rpt_data_cache.template_id IS '模板ID';
COMMENT ON COLUMN rpt_data_cache.cache_key IS '缓存键';
COMMENT ON COLUMN rpt_data_cache.cache_data IS '缓存数据（JSONB格式）';
COMMENT ON COLUMN rpt_data_cache.data_count IS '数据条数';
COMMENT ON COLUMN rpt_data_cache.data_size_bytes IS '数据大小（字节）';
COMMENT ON COLUMN rpt_data_cache.cache_time IS '缓存生成时间';
COMMENT ON COLUMN rpt_data_cache.expire_time IS '缓存过期时间';
COMMENT ON COLUMN rpt_data_cache.is_valid IS '是否有效（0无效/1有效）';
COMMENT ON COLUMN rpt_data_cache.error_message IS '错误信息';
COMMENT ON COLUMN rpt_data_cache.created_at IS '创建时间';
