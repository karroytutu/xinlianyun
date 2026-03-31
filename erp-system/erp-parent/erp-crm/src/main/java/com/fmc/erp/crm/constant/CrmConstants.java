package com.fmc.erp.crm.constant;

/**
 * CRM服务常量
 * <p>
 * 定义CRM模块使用的各种常量
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public final class CrmConstants {

    private CrmConstants() {
        // 私有构造方法，防止实例化
    }

    // ==================== 编码前缀 ====================
    /**
     * 客户编码前缀
     */
    public static final String CUSTOMER_CODE_PREFIX = "CUS";

    /**
     * 投诉单号前缀
     */
    public static final String COMPLAINT_NO_PREFIX = "CP";

    // ==================== Redis缓存Key前缀 ====================
    /**
     * CRM缓存根前缀
     */
    public static final String CACHE_PREFIX = "erp:crm:";

    /**
     * 客户缓存Key前缀
     */
    public static final String CACHE_CUSTOMER_PREFIX = CACHE_PREFIX + "customer:";

    /**
     * 客户编码映射缓存Key前缀
     */
    public static final String CACHE_CUSTOMER_CODE_PREFIX = CACHE_PREFIX + "customer:code:";

    /**
     * 信用额度缓存Key前缀
     */
    public static final String CACHE_CREDIT_PREFIX = CACHE_PREFIX + "credit:";

    /**
     * 客户下拉列表缓存Key
     */
    public static final String CACHE_CUSTOMER_OPTIONS = CACHE_PREFIX + "customer:options";

    /**
     * 客户缓存过期时间（分钟）
     */
    public static final long CACHE_CUSTOMER_EXPIRE_MINUTES = 30;

    /**
     * 信用额度缓存过期时间（分钟）
     */
    public static final long CACHE_CREDIT_EXPIRE_MINUTES = 10;

    /**
     * 客户下拉列表缓存过期时间（分钟）
     */
    public static final long CACHE_OPTIONS_EXPIRE_MINUTES = 60;

    // ==================== 信用额度相关 ====================
    /**
     * 信用额度分布式锁Key前缀
     */
    public static final String CREDIT_LOCK_PREFIX = CACHE_PREFIX + "credit:lock:";

    /**
     * 信用额度锁过期时间（秒）
     */
    public static final long CREDIT_LOCK_EXPIRE_SECONDS = 10;

    // ==================== 默认配置 ====================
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

    // ==================== 状态相关 ====================
    /**
     * 删除标记：未删除
     */
    public static final int NOT_DELETED = 0;

    /**
     * 删除标记：已删除
     */
    public static final int IS_DELETED = 1;

    /**
     * 是否默认：否
     */
    public static final int NOT_DEFAULT = 0;

    /**
     * 是否默认：是
     */
    public static final int IS_DEFAULT = 1;

    /**
     * 是否决策人：否
     */
    public static final int NOT_DECISION_MAKER = 0;

    /**
     * 是否决策人：是
     */
    public static final int IS_DECISION_MAKER = 1;
}
