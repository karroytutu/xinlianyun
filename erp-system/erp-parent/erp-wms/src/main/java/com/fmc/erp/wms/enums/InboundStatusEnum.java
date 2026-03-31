package com.fmc.erp.wms.enums;

import lombok.Getter;

/**
 * 入库单状态枚举
 * <p>
 * 入库单状态流转：草稿 → 待收货 → 收货中 → 已完成
 * 任何状态都可以取消
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum InboundStatusEnum {

    /**
     * 草稿
     */
    DRAFT(1, "草稿"),

    /**
     * 待收货
     */
    PENDING_RECEIVE(2, "待收货"),

    /**
     * 收货中
     */
    RECEIVING(3, "收货中"),

    /**
     * 已完成
     */
    COMPLETED(4, "已完成"),

    /**
     * 已取消
     */
    CANCELLED(5, "已取消");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 状态描述
     */
    private final String desc;

    InboundStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，未找到返回null
     */
    public static InboundStatusEnum getByCode(int code) {
        for (InboundStatusEnum status : values()) {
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
        return this == DRAFT || this == PENDING_RECEIVE;
    }

    /**
     * 判断是否可以收货
     *
     * @return true-可收货，false-不可收货
     */
    public boolean canReceive() {
        return this == PENDING_RECEIVE || this == RECEIVING;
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
