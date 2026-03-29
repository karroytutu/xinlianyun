package com.fmc.erp.common.constant;

/**
 * Redis Key常量定义
 * <p>
 * 定义系统中使用的Redis Key前缀和完整Key格式
 * Key格式: erp:{module}:{entity}:{id}
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public final class RedisConstants {

    private RedisConstants() {
        // 私有构造方法，防止实例化
    }

    // ==================== Key前缀 ====================

    /**
     * 全局Key前缀
     */
    public static final String KEY_PREFIX = "erp:";

    /**
     * 开发环境Key前缀
     */
    public static final String DEV_KEY_PREFIX = "erp:dev:";

    /**
     * 生产环境Key前缀
     */
    public static final String PROD_KEY_PREFIX = "erp:prod:";

    // ==================== 系统模块 (system) ====================

    /**
     * 用户Token前缀
     */
    public static final String USER_TOKEN = KEY_PREFIX + "system:user:token:";

    /**
     * 用户信息前缀
     */
    public static final String USER_INFO = KEY_PREFIX + "system:user:info:";

    /**
     * 用户权限前缀
     */
    public static final String USER_PERMISSION = KEY_PREFIX + "system:user:permission:";

    /**
     * 用户角色前缀
     */
    public static final String USER_ROLE = KEY_PREFIX + "system:user:role:";

    /**
     * 验证码前缀
     */
    public static final String CAPTCHA = KEY_PREFIX + "system:captcha:";

    /**
     * 登录失败次数前缀
     */
    public static final String LOGIN_FAIL_COUNT = KEY_PREFIX + "system:login:fail:";

    // ==================== 基础资料模块 (basics) ====================

    /**
     * 商品信息前缀
     */
    public static final String PRODUCT_INFO = KEY_PREFIX + "basics:product:";

    /**
     * 商品SKU前缀
     */
    public static final String PRODUCT_SKU = KEY_PREFIX + "basics:product:sku:";

    /**
     * 供应商信息前缀
     */
    public static final String SUPPLIER_INFO = KEY_PREFIX + "basics:supplier:";

    /**
     * 仓库信息前缀
     */
    public static final String WAREHOUSE_INFO = KEY_PREFIX + "basics:warehouse:";

    /**
     * 车辆信息前缀
     */
    public static final String VEHICLE_INFO = KEY_PREFIX + "basics:vehicle:";

    // ==================== 客户关系模块 (crm) ====================

    /**
     * 客户信息前缀
     */
    public static final String CUSTOMER_INFO = KEY_PREFIX + "crm:customer:";

    /**
     * 客户联系人前缀
     */
    public static final String CUSTOMER_CONTACT = KEY_PREFIX + "crm:contact:";

    // ==================== 订单模块 (order) ====================

    /**
     * 销售订单前缀
     */
    public static final String SALES_ORDER = KEY_PREFIX + "order:sales:";

    /**
     * 采购订单前缀
     */
    public static final String PURCHASE_ORDER = KEY_PREFIX + "order:purchase:";

    /**
     * 订单锁前缀（防止重复提交）
     */
    public static final String ORDER_LOCK = KEY_PREFIX + "order:lock:";

    // ==================== 仓储模块 (wms) ====================

    /**
     * 库存信息前缀
     */
    public static final String INVENTORY = KEY_PREFIX + "wms:inventory:";

    /**
     * 库存锁前缀（防止超卖）
     */
    public static final String INVENTORY_LOCK = KEY_PREFIX + "wms:inventory:lock:";

    /**
     * 配送单前缀
     */
    public static final String DELIVERY = KEY_PREFIX + "wms:delivery:";

    // ==================== 营销模块 (marketing) ====================

    /**
     * 优惠券前缀
     */
    public static final String COUPON = KEY_PREFIX + "marketing:coupon:";

    /**
     * 促销活动前缀
     */
    public static final String PROMOTION = KEY_PREFIX + "marketing:promotion:";

    // ==================== 分布式锁相关 ====================

    /**
     * 分布式锁前缀
     */
    public static final String DISTRIBUTED_LOCK = KEY_PREFIX + "lock:";

    /**
     * 获取完整的用户Token Key
     *
     * @param token 令牌
     * @return 完整的Redis Key
     */
    public static String getUserTokenKey(String token) {
        return USER_TOKEN + token;
    }

    /**
     * 获取完整的用户信息Key
     *
     * @param userId 用户ID
     * @return 完整的Redis Key
     */
    public static String getUserInfoKey(Long userId) {
        return USER_INFO + userId;
    }

    /**
     * 获取完整的验证码Key
     *
     * @param key 验证码标识
     * @return 完整的Redis Key
     */
    public static String getCaptchaKey(String key) {
        return CAPTCHA + key;
    }

    /**
     * 获取完整的库存Key
     *
     * @param warehouseId 仓库ID
     * @param productId   商品ID
     * @return 完整的Redis Key
     */
    public static String getInventoryKey(Long warehouseId, Long productId) {
        return INVENTORY + warehouseId + ":" + productId;
    }
}
