package com.fmc.erp.order.enums;

import lombok.Getter;

/**
 * 销售订单状态枚举
 * <p>
 * 订单状态流转：草稿 → 已提交 → 已确认 → 仓库处理中 → 已发货 → 已送达 → 已完成
 * 任何状态（已发货之后除外）都可以取消
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum SalesOrderStatusEnum {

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
     * 仓库处理中
     */
    IN_WAREHOUSE(4, "仓库处理中"),

    /**
     * 已发货
     */
    SHIPPED(5, "已发货"),

    /**
     * 已送达
     */
    DELIVERED(6, "已送达"),

    /**
     * 已完成
     */
    COMPLETED(7, "已完成"),

    /**
     * 已取消
     */
    CANCELLED(8, "已取消");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 状态描述
     */
    private final String description;

    SalesOrderStatusEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，未找到返回null
     */
    public static SalesOrderStatusEnum fromCode(int code) {
        for (SalesOrderStatusEnum status : values()) {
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
        return this == DRAFT || this == SUBMITTED || this == CONFIRMED || this == IN_WAREHOUSE;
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
     * 判断是否可以发货
     *
     * @return true-可发货，false-不可发货
     */
    public boolean canShip() {
        return this == IN_WAREHOUSE;
    }

    /**
     * 判断是否可以签收
     *
     * @return true-可签收，false-不可签收
     */
    public boolean canReceive() {
        return this == SHIPPED;
    }
}
