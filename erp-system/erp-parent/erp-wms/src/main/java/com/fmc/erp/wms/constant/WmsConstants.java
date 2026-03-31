package com.fmc.erp.wms.constant;

/**
 * 仓储服务常量类
 * <p>
 * 定义仓储服务中使用的常量，包括：
 * - 单据编号前缀
 * - Redis Key 前缀
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public final class WmsConstants {

    private WmsConstants() {
        // 私有构造方法，防止实例化
    }

    // ==================== 单据编号前缀 ====================
    /**
     * 入库单号前缀
     */
    public static final String INBOUND_NO_PREFIX = "IN";

    /**
     * 出库单号前缀
     */
    public static final String OUTBOUND_NO_PREFIX = "OUT";

    /**
     * 配送单号前缀
     */
    public static final String DELIVERY_NO_PREFIX = "DL";

    /**
     * 预留单号前缀
     */
    public static final String RESERVE_NO_PREFIX = "RS";

    /**
     * 盘点单号前缀
     */
    public static final String STOCK_CHECK_NO_PREFIX = "CK";

    // ==================== Redis Key 前缀 ====================
    /**
     * 序列号Redis Key前缀
     */
    public static final String SERIAL_NUMBER_KEY = "erp:wms:seq:";

    /**
     * 库存缓存Redis Key前缀
     */
    public static final String INVENTORY_CACHE_KEY = "erp:wms:inventory:";

    /**
     * 预留缓存Redis Key前缀
     */
    public static final String RESERVE_CACHE_KEY = "erp:wms:reserve:";

    /**
     * 配送缓存Redis Key前缀
     */
    public static final String DELIVERY_CACHE_KEY = "erp:wms:delivery:";

    // ==================== 来源类型 ====================
    /**
     * 来源类型：入库单
     */
    public static final String SOURCE_TYPE_INBOUND = "INBOUND";

    /**
     * 来源类型：出库单
     */
    public static final String SOURCE_TYPE_OUTBOUND = "OUTBOUND";

    /**
     * 来源类型：订单
     */
    public static final String SOURCE_TYPE_ORDER = "ORDER";

    /**
     * 来源类型：盘点单
     */
    public static final String SOURCE_TYPE_STOCK_CHECK = "STOCK_CHECK";

    /**
     * 来源类型：调整
     */
    public static final String SOURCE_TYPE_ADJUST = "ADJUST";

    // ==================== 默认值 ====================
    /**
     * 默认页码
     */
    public static final int DEFAULT_PAGE = 1;

    /**
     * 默认每页条数
     */
    public static final int DEFAULT_SIZE = 10;

    /**
     * 最大每页条数
     */
    public static final int MAX_SIZE = 100;

    // ==================== 库存相关常量 ====================
    /**
     * 库存预警下限比例（安全库存的百分比）
     */
    public static final int INVENTORY_WARNING_LOW_RATIO = 20;

    /**
     * 库存预警上限比例（最大库存的百分比）
     */
    public static final int INVENTORY_WARNING_HIGH_RATIO = 90;

    /**
     * 批次号日期格式
     */
    public static final String BATCH_NO_DATE_FORMAT = "yyyyMMdd";
}
