-- ============================================================
-- 创建轮播图配置表 mst_banner
-- 版本: V1.0.11
-- 说明: 新增首页轮播图配置表，供小程序商城首页使用
-- ============================================================

CREATE TABLE IF NOT EXISTS mst_banner (
    id                BIGINT          NOT NULL,
    title             VARCHAR(100)    NOT NULL,
    image_url         VARCHAR(500)    NOT NULL,
    link_type         VARCHAR(20)     NOT NULL DEFAULT 'none',
    link_value        VARCHAR(500)    NULL,
    sort_order        INT             NOT NULL DEFAULT 0,
    status            SMALLINT        NOT NULL DEFAULT 1,
    created_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by        BIGINT          NULL,
    updated_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by        BIGINT          NULL,
    is_deleted        SMALLINT        NOT NULL DEFAULT 0,
    version           BIGINT          NOT NULL DEFAULT 0,
    remark            VARCHAR(500)    NULL,
    CONSTRAINT pk_mst_banner PRIMARY KEY (id)
);

COMMENT ON TABLE mst_banner IS '首页轮播图配置表';
COMMENT ON COLUMN mst_banner.id IS '主键ID (Snowflake)';
COMMENT ON COLUMN mst_banner.title IS '轮播图标题';
COMMENT ON COLUMN mst_banner.image_url IS '图片URL';
COMMENT ON COLUMN mst_banner.link_type IS '链接类型: product-商品 promotion-促销活动 url-外部链接 none-无链接';
COMMENT ON COLUMN mst_banner.link_value IS '链接值（商品ID/活动ID/外部URL）';
COMMENT ON COLUMN mst_banner.sort_order IS '排序号，越小越靠前';
COMMENT ON COLUMN mst_banner.status IS '状态: 1-启用 0-禁用';

CREATE INDEX IF NOT EXISTS idx_mst_banner_status ON mst_banner (status, sort_order) WHERE is_deleted = 0;

-- 初始化示例数据（可选，便于测试）
-- INSERT INTO mst_banner (id, title, image_url, link_type, sort_order, status)
-- VALUES (1, '春节特惠', 'https://example.com/banner1.png', 'none', 1, 1);
