package com.fmc.erp.order.enums;

import lombok.Getter;

/**
 * 订单服务业务错误码枚举
 * <p>
 * 错误码范围：300101-300305
 * - 300101-300108: 销售订单相关
 * - 300201-300204: 采购订单相关
 * - 300301-300305: 退货相关
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum OrderErrorCode {

    // ==================== 销售订单相关 300101-300108 ====================
    /**
     * 订单不存在
     */
    ORDER_NOT_FOUND(300101, "订单不存在"),

    /**
     * 订单状态不允许操作
     */
    ORDER_STATUS_INVALID(300102, "订单状态不允许操作"),

    /**
     * 订单明细为空
     */
    ORDER_ITEMS_EMPTY(300103, "订单明细为空"),

    /**
     * 订单金额计算错误
     */
    ORDER_AMOUNT_ERROR(300104, "订单金额计算错误"),

    /**
     * 客户信用额度不足
     */
    CREDIT_INSUFFICIENT(300105, "客户信用额度不足"),

    /**
     * 商品库存不足
     */
    INVENTORY_INSUFFICIENT(300106, "商品库存不足"),

    /**
     * 订单号已存在
     */
    ORDER_NO_EXISTS(300107, "订单号已存在"),

    /**
     * 订单已存在关联数据，无法删除
     */
    ORDER_HAS_RELATED_DATA(300108, "订单已存在关联数据，无法删除"),

    // ==================== 采购订单相关 300201-300204 ====================
    /**
     * 采购订单不存在
     */
    PURCHASE_ORDER_NOT_FOUND(300201, "采购订单不存在"),

    /**
     * 采购订单状态不允许操作
     */
    PURCHASE_ORDER_STATUS_INVALID(300202, "采购订单状态不允许操作"),

    /**
     * 采购订单明细为空
     */
    PURCHASE_ORDER_ITEMS_EMPTY(300203, "采购订单明细为空"),

    /**
     * 采购订单已入库，无法删除
     */
    PURCHASE_ORDER_RECEIVED(300204, "采购订单已入库，无法删除"),

    // ==================== 退货相关 300301-300305 ====================
    /**
     * 退货单不存在
     */
    RETURN_ORDER_NOT_FOUND(300301, "退货单不存在"),

    /**
     * 退货单状态不允许操作
     */
    RETURN_ORDER_STATUS_INVALID(300302, "退货单状态不允许操作"),

    /**
     * 退货数量超过可退数量
     */
    RETURN_QUANTITY_EXCEEDED(300303, "退货数量超过可退数量"),

    /**
     * 退货单已审核
     */
    RETURN_ORDER_APPROVED(300304, "退货单已审核"),

    /**
     * 退货单已入库
     */
    RETURN_ORDER_RECEIVED(300305, "退货单已入库");

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误消息
     */
    private final String message;

    OrderErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 根据错误码获取枚举
     *
     * @param code 错误码
     * @return 枚举对象，未找到返回null
     */
    public static OrderErrorCode fromCode(int code) {
        for (OrderErrorCode errorCode : values()) {
            if (errorCode.getCode() == code) {
                return errorCode;
            }
        }
        return null;
    }
}
