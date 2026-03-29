package com.fmc.erp.common.constant;

/**
 * 通用常量定义
 * <p>
 * 定义系统中使用的通用常量
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public final class CommonConstants {

    private CommonConstants() {
        // 私有构造方法，防止实例化
    }

    // ==================== 删除标记 ====================

    /**
     * 未删除
     */
    public static final int NOT_DELETED = 0;

    /**
     * 已删除
     */
    public static final int DELETED = 1;

    // ==================== 认证相关 ====================

    /**
     * 认证请求头
     */
    public static final String AUTH_HEADER = "Authorization";

    /**
     * Token前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * Token在请求头中的长度（Bearer + 空格）
     */
    public static final int TOKEN_PREFIX_LENGTH = TOKEN_PREFIX.length();

    // ==================== 状态相关 ====================

    /**
     * 启用状态
     */
    public static final int STATUS_ENABLED = 1;

    /**
     * 禁用状态
     */
    public static final int STATUS_DISABLED = 0;

    /**
     * 是
     */
    public static final int YES = 1;

    /**
     * 否
     */
    public static final int NO = 0;

    // ==================== 分页相关 ====================

    /**
     * 默认页码
     */
    public static final int DEFAULT_PAGE = 1;

    /**
     * 默认每页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 最大每页大小
     */
    public static final int MAX_PAGE_SIZE = 100;

    // ==================== 时间相关 ====================

    /**
     * 默认日期格式
     */
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    /**
     * 默认日期时间格式
     */
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    // ==================== 字符编码 ====================

    /**
     * UTF-8编码
     */
    public static final String UTF8 = "UTF-8";

    /**
     * Content-Type: application/json
     */
    public static final String CONTENT_TYPE_JSON = "application/json";

    // ==================== 系统相关 ====================

    /**
     * 系统管理员ID
     */
    public static final Long SYSTEM_ADMIN_ID = 1L;

    /**
     * 系统名称
     */
    public static final String SYSTEM_NAME = "FMC ERP";
}
