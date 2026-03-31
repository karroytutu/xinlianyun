package com.fmc.erp.wms.enums;

import lombok.Getter;

/**
 * 仓储服务业务错误码枚举
 * <p>
 * 错误码范围：400xxx
 * - 400101-400108: 库存相关
 * - 400201-400206: 入库单相关
 * - 400301-400308: 出库单相关
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum WmsErrorCode {

    // ==================== 库存相关错误码 400101-400108 ====================
    /**
     * 库存不足
     */
    INVENTORY_NOT_ENOUGH(400101, "库存不足"),

    /**
     * 批次不存在
     */
    BATCH_NOT_FOUND(400102, "批次不存在"),

    /**
     * 库存预留失败
     */
    RESERVE_FAILED(400103, "库存预留失败"),

    /**
     * 库存扣减失败
     */
    DEDUCT_FAILED(400104, "库存扣减失败"),

    /**
     * 库存不存在
     */
    INVENTORY_NOT_FOUND(400105, "库存不存在"),

    /**
     * 库存已冻结
     */
    INVENTORY_FROZEN(400106, "库存已冻结"),

    /**
     * 批次已过期
     */
    BATCH_EXPIRED(400107, "批次已过期"),

    /**
     * 库存调整失败
     */
    ADJUST_FAILED(400108, "库存调整失败"),

    /**
     * 库存更新冲突（乐观锁）
     */
    INVENTORY_UPDATE_CONFLICT(400109, "库存更新冲突，请重试"),

    // ==================== 入库单相关错误码 400201-400206 ====================
    /**
     * 入库单不存在
     */
    INBOUND_NOT_FOUND(400201, "入库单不存在"),

    /**
     * 入库单状态不允许操作
     */
    INBOUND_STATUS_INVALID(400202, "入库单状态不允许操作"),

    /**
     * 入库数量超出预期
     */
    INBOUND_QTY_EXCEEDED(400203, "入库数量超出预期"),

    /**
     * 入库单已存在
     */
    INBOUND_ALREADY_EXISTS(400204, "入库单已存在"),

    /**
     * 入库单明细不存在
     */
    INBOUND_ITEM_NOT_FOUND(400205, "入库单明细不存在"),

    /**
     * 入库单已完成
     */
    INBOUND_ALREADY_COMPLETED(400206, "入库单已完成"),

    // ==================== 出库单相关错误码 400301-400308 ====================
    /**
     * 出库单不存在
     */
    OUTBOUND_NOT_FOUND(400301, "出库单不存在"),

    /**
     * 出库单状态不允许操作
     */
    OUTBOUND_STATUS_INVALID(400302, "出库单状态不允许操作"),

    /**
     * 拣货数量不匹配
     */
    PICK_QTY_MISMATCH(400303, "拣货数量不匹配"),

    /**
     * 出库单已存在
     */
    OUTBOUND_ALREADY_EXISTS(400304, "出库单已存在"),

    /**
     * 出库单明细不存在
     */
    OUTBOUND_ITEM_NOT_FOUND(400305, "出库单明细不存在"),

    /**
     * 出库数量超过库存
     */
    OUTBOUND_QTY_EXCEEDED(400306, "出库数量超过库存"),

    /**
     * 出库单已发货
     */
    OUTBOUND_ALREADY_SHIPPED(400307, "出库单已发货"),

    /**
     * 出库单已取消
     */
    OUTBOUND_ALREADY_CANCELLED(400308, "出库单已取消");

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误消息
     */
    private final String message;

    WmsErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 根据错误码获取枚举
     *
     * @param code 错误码
     * @return 枚举对象，未找到返回null
     */
    public static WmsErrorCode getByCode(int code) {
        for (WmsErrorCode errorCode : values()) {
            if (errorCode.getCode() == code) {
                return errorCode;
            }
        }
        return null;
    }
}
