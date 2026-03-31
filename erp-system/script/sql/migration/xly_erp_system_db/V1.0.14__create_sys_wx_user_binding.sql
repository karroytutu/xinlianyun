-- ============================================
-- 微信用户绑定表
-- 用于存储微信小程序用户与CRM客户的绑定关系
-- ============================================

CREATE TABLE IF NOT EXISTS sys_wx_user_binding (
    id                  BIGINT          NOT NULL,
    openid              VARCHAR(64)     NOT NULL,
    union_id            VARCHAR(64)     NULL,
    customer_id         BIGINT          NULL,
    session_key         VARCHAR(128)    NULL,
    nickname            VARCHAR(64)     NULL,
    avatar_url          VARCHAR(500)    NULL,
    phone               VARCHAR(20)     NULL,
    last_login_time     TIMESTAMP       NULL,
    login_count         INT             NOT NULL DEFAULT 0,
    status              SMALLINT        NOT NULL DEFAULT 1,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by          BIGINT          NULL,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by          BIGINT          NULL,
    is_deleted          SMALLINT        NOT NULL DEFAULT 0,
    version             BIGINT          NOT NULL DEFAULT 0,
    
    CONSTRAINT pk_sys_wx_user_binding PRIMARY KEY (id),
    CONSTRAINT uk_sys_wx_user_binding_openid UNIQUE (openid)
);

-- 创建索引
CREATE INDEX idx_sys_wx_user_binding_customer ON sys_wx_user_binding (customer_id);

-- 添加注释
COMMENT ON TABLE sys_wx_user_binding IS '微信用户绑定表';
COMMENT ON COLUMN sys_wx_user_binding.id IS '主键';
COMMENT ON COLUMN sys_wx_user_binding.openid IS '微信openid';
COMMENT ON COLUMN sys_wx_user_binding.union_id IS '微信unionid（可选）';
COMMENT ON COLUMN sys_wx_user_binding.customer_id IS '关联CRM客户ID，可为空表示未绑定客户';
COMMENT ON COLUMN sys_wx_user_binding.session_key IS '微信session_key（加密存储）';
COMMENT ON COLUMN sys_wx_user_binding.nickname IS '微信昵称';
COMMENT ON COLUMN sys_wx_user_binding.avatar_url IS '微信头像URL';
COMMENT ON COLUMN sys_wx_user_binding.phone IS '手机号';
COMMENT ON COLUMN sys_wx_user_binding.last_login_time IS '最后登录时间';
COMMENT ON COLUMN sys_wx_user_binding.login_count IS '登录次数';
COMMENT ON COLUMN sys_wx_user_binding.status IS '状态：1-正常 0-禁用';
COMMENT ON COLUMN sys_wx_user_binding.created_at IS '创建时间';
COMMENT ON COLUMN sys_wx_user_binding.created_by IS '创建人ID';
COMMENT ON COLUMN sys_wx_user_binding.updated_at IS '更新时间';
COMMENT ON COLUMN sys_wx_user_binding.updated_by IS '更新人ID';
COMMENT ON COLUMN sys_wx_user_binding.is_deleted IS '删除标记：0-未删除 1-已删除';
COMMENT ON COLUMN sys_wx_user_binding.version IS '乐观锁版本号';
