package com.fmc.erp.order.enums;

import lombok.Getter;

/**
 * 采购订单状态枚举
 * <p>
 * 订单状态流转：草稿 → 已提交 → 已确认 → 部分入库 → 已完成
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum PurchaseOrderStatusEnum {

    /**
     * 草稿
     */
    DRAFT(1, "草稿"),

    /**
     * 已提交
     */
    SUBMITTED(2, "已提交"),

    /**
     * 已确认
     */
    CONFIRMED(3, "已确认"),

    /**
     * 部分入库
     */
    PARTIAL_RECEIVED(4, "部分入库"),

    /**
     * 已完成
     */
    COMPLETED(5, "已完成"),

    /**
     * 已取消
     */
    CANCELLED(6, "已取消");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 状态描述
     */
    private final String description;

    PurchaseOrderStatusEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，未找到返回null
     */
    public static PurchaseOrderStatusEnum fromCode(int code) {
        for (PurchaseOrderStatusEnum status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否可以编辑
     *
     * @return true-可编辑，false-不可编辑
     */
    public boolean canEdit() {
        return this == DRAFT;
    }

    /**
     * 判断是否可以取消
     *
     * @return true-可取消，false-不可取消
     */
    public boolean canCancel() {
        return this == DRAFT || this == SUBMITTED || this == CONFIRMED;
    }

    /**
     * 判断是否可以删除
     *
     * @return true-可删除，false-不可删除
     */
    public boolean canDelete() {
        return this == DRAFT;
    }

    /**
     * 判断是否可以入库
     *
     * @return true-可入库，false-不可入库
     */
    public boolean canReceive() {
        return this == CONFIRMED || this == PARTIAL_RECEIVED;
    }
}
