-- ============================================
-- 报表历史数据表
-- ============================================
CREATE TABLE IF NOT EXISTS rpt_report_history (
    id              BIGINT          NOT NULL,
    template_id     BIGINT          NOT NULL,
    report_date     DATE            NOT NULL,
    report_period   VARCHAR(20)     NOT NULL,
    summary_data    JSONB           NOT NULL,
    detail_data     JSONB,
    generate_time   TIMESTAMP       NOT NULL,
    data_version    INT             NOT NULL DEFAULT 1,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT pk_rpt_report_history PRIMARY KEY (id),
    CONSTRAINT uk_template_date UNIQUE (template_id, report_date)
);

-- 创建索引
CREATE INDEX idx_report_date ON rpt_report_history(report_date);

-- 添加注释
COMMENT ON TABLE rpt_report_history IS '报表历史数据表';
COMMENT ON COLUMN rpt_report_history.id IS '主键';
COMMENT ON COLUMN rpt_report_history.template_id IS '模板ID';
COMMENT ON COLUMN rpt_report_history.report_date IS '报表日期';
COMMENT ON COLUMN rpt_report_history.report_period IS '报表周期（DAILY/WEEKLY/MONTHLY）';
COMMENT ON COLUMN rpt_report_history.summary_data IS '汇总数据（JSONB格式）';
COMMENT ON COLUMN rpt_report_history.detail_data IS '明细数据（JSONB格式）';
COMMENT ON COLUMN rpt_report_history.generate_time IS '生成时间';
COMMENT ON COLUMN rpt_report_history.data_version IS '数据版本号';
COMMENT ON COLUMN rpt_report_history.created_at IS '创建时间';
