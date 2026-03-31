package com.fmc.erp.wms.enums;

import lombok.Getter;

/**
 * 出库单状态枚举
 * <p>
 * 出库单状态流转：草稿 → 待拣货 → 拣货中 → 待核对 → 已发货 → 配送中 → 已送达
 * 任何状态（已发货之后除外）都可以取消
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum OutboundStatusEnum {

    /**
     * 草稿
     */
    DRAFT(1, "草稿"),

    /**
     * 待拣货
     */
    PENDING_PICK(2, "待拣货"),

    /**
     * 拣货中
     */
    PICKING(3, "拣货中"),

    /**
     * 待核对
     */
    PENDING_CHECK(4, "待核对"),

    /**
     * 已发货
     */
    SHIPPED(5, "已发货"),

    /**
     * 配送中
     */
    DELIVERING(6, "配送中"),

    /**
     * 已送达
     */
    DELIVERED(7, "已送达"),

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
    private final String desc;

    OutboundStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，未找到返回null
     */
    public static OutboundStatusEnum getByCode(int code) {
        for (OutboundStatusEnum status : values()) {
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
        return this == DRAFT || this == PENDING_PICK || this == PICKING || this == PENDING_CHECK;
    }

    /**
     * 判断是否可以拣货
     *
     * @return true-可拣货，false-不可拣货
     */
    public boolean canPick() {
        return this == PENDING_PICK || this == PICKING;
    }

    /**
     * 判断是否可以核对
     *
     * @return true-可核对，false-不可核对
     */
    public boolean canCheck() {
        return this == PENDING_CHECK;
    }

    /**
     * 判断是否可以发货
     *
     * @return true-可发货，false-不可发货
     */
    public boolean canShip() {
        return this == PENDING_CHECK;
    }

    /**
     * 判断是否可以删除
     *
     * @return true-可删除，false-不可删除
     */
    public boolean canDelete() {
        return this == DRAFT;
    }
}
