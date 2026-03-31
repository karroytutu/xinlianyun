-- ============================================
-- 报表模板表
-- ============================================
CREATE TABLE IF NOT EXISTS rpt_report_template (
    id                  BIGINT          NOT NULL,
    template_code       VARCHAR(50)     NOT NULL,
    template_name       VARCHAR(100)    NOT NULL,
    report_type         VARCHAR(20)     NOT NULL,
    report_category     VARCHAR(20)     NOT NULL DEFAULT 'DAILY',
    description         VARCHAR(500),
    data_source         VARCHAR(500),
    cache_strategy      VARCHAR(20)     NOT NULL DEFAULT 'SCHEDULED',
    cache_expire_minutes INT            NOT NULL DEFAULT 60,
    schedule_cron       VARCHAR(100),
    is_active           SMALLINT        NOT NULL DEFAULT 1,
    remark              VARCHAR(500),
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by          BIGINT,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by          BIGINT,
    is_deleted          SMALLINT        NOT NULL DEFAULT 0,
    version             BIGINT          NOT NULL DEFAULT 0,
    
    CONSTRAINT pk_rpt_report_template PRIMARY KEY (id),
    CONSTRAINT uk_template_code UNIQUE (template_code)
);

-- 创建索引
CREATE INDEX idx_report_type ON rpt_report_template(report_type);
CREATE INDEX idx_is_active ON rpt_report_template(is_active);

-- 添加注释
COMMENT ON TABLE rpt_report_template IS '报表模板表';
COMMENT ON COLUMN rpt_report_template.id IS '主键';
COMMENT ON COLUMN rpt_report_template.template_code IS '模板编码';
COMMENT ON COLUMN rpt_report_template.template_name IS '模板名称';
COMMENT ON COLUMN rpt_report_template.report_type IS '报表类型（SALES/INVENTORY/FINANCE/OPERATION/PURCHASE/CUSTOMER/SUPPLIER/DELIVERY）';
COMMENT ON COLUMN rpt_report_template.report_category IS '报表分类（DAILY/WEEKLY/MONTHLY/REALTIME）';
COMMENT ON COLUMN rpt_report_template.description IS '报表描述';
COMMENT ON COLUMN rpt_report_template.data_source IS '数据来源服务配置（JSON格式）';
COMMENT ON COLUMN rpt_report_template.cache_strategy IS '缓存策略（REALTIME/SCHEDULED/MANUAL）';
COMMENT ON COLUMN rpt_report_template.cache_expire_minutes IS '缓存过期时间（分钟）';
COMMENT ON COLUMN rpt_report_template.schedule_cron IS '定时调度表达式';
COMMENT ON COLUMN rpt_report_template.is_active IS '是否启用（0禁用/1启用）';
COMMENT ON COLUMN rpt_report_template.remark IS '备注';
COMMENT ON COLUMN rpt_report_template.created_at IS '创建时间';
COMMENT ON COLUMN rpt_report_template.created_by IS '创建人ID';
COMMENT ON COLUMN rpt_report_template.updated_at IS '更新时间';
COMMENT ON COLUMN rpt_report_template.updated_by IS '更新人ID';
COMMENT ON COLUMN rpt_report_template.is_deleted IS '删除标记（0未删除/1已删除）';
COMMENT ON COLUMN rpt_report_template.version IS '乐观锁版本号';
