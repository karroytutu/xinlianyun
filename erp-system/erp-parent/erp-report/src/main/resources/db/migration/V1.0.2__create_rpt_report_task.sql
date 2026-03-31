-- ============================================
-- 报表任务调度表
-- ============================================
CREATE TABLE IF NOT EXISTS rpt_report_task (
    id                      BIGINT          NOT NULL,
    task_name               VARCHAR(100)    NOT NULL,
    template_id             BIGINT          NOT NULL,
    task_type               VARCHAR(20)     NOT NULL,
    schedule_cron           VARCHAR(100)    NOT NULL,
    last_execute_time       TIMESTAMP,
    next_execute_time       TIMESTAMP,
    execute_status          VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    last_execute_duration   INT,
    execute_count           INT             NOT NULL DEFAULT 0,
    success_count           INT             NOT NULL DEFAULT 0,
    fail_count              INT             NOT NULL DEFAULT 0,
    error_message           TEXT,
    is_active               SMALLINT        NOT NULL DEFAULT 1,
    created_at              TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by              BIGINT,
    updated_at              TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by              BIGINT,
    is_deleted              SMALLINT        NOT NULL DEFAULT 0,
    version                 BIGINT          NOT NULL DEFAULT 0,
    
    CONSTRAINT pk_rpt_report_task PRIMARY KEY (id)
);

-- 创建索引
CREATE INDEX idx_template_id ON rpt_report_task(template_id);
CREATE INDEX idx_next_execute_time ON rpt_report_task(next_execute_time);
CREATE INDEX idx_is_active ON rpt_report_task(is_active);

-- 添加注释
COMMENT ON TABLE rpt_report_task IS '报表任务调度表';
COMMENT ON COLUMN rpt_report_task.id IS '主键';
COMMENT ON COLUMN rpt_report_task.task_name IS '任务名称';
COMMENT ON COLUMN rpt_report_task.template_id IS '模板ID';
COMMENT ON COLUMN rpt_report_task.task_type IS '任务类型（FULL_REFRESH/INCREMENTAL）';
COMMENT ON COLUMN rpt_report_task.schedule_cron IS '调度表达式';
COMMENT ON COLUMN rpt_report_task.last_execute_time IS '上次执行时间';
COMMENT ON COLUMN rpt_report_task.next_execute_time IS '下次执行时间';
COMMENT ON COLUMN rpt_report_task.execute_status IS '执行状态（PENDING/RUNNING/SUCCESS/FAILED）';
COMMENT ON COLUMN rpt_report_task.last_execute_duration IS '上次执行耗时（毫秒）';
COMMENT ON COLUMN rpt_report_task.execute_count IS '累计执行次数';
COMMENT ON COLUMN rpt_report_task.success_count IS '累计成功次数';
COMMENT ON COLUMN rpt_report_task.fail_count IS '累计失败次数';
COMMENT ON COLUMN rpt_report_task.error_message IS '最近一次错误信息';
COMMENT ON COLUMN rpt_report_task.is_active IS '是否启用（0禁用/1启用）';
COMMENT ON COLUMN rpt_report_task.created_at IS '创建时间';
COMMENT ON COLUMN rpt_report_task.created_by IS '创建人ID';
COMMENT ON COLUMN rpt_report_task.updated_at IS '更新时间';
COMMENT ON COLUMN rpt_report_task.updated_by IS '更新人ID';
COMMENT ON COLUMN rpt_report_task.is_deleted IS '删除标记（0未删除/1已删除）';
COMMENT ON COLUMN rpt_report_task.version IS '乐观锁版本号';
