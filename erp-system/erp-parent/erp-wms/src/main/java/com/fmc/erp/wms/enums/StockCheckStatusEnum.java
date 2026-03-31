package com.fmc.erp.wms.enums;

import lombok.Getter;

/**
 * 盘点单状态枚举
 * <p>
 * 盘点单状态流转：待盘点 → 盘点中 → 待审核 → 已完成
 * 任何状态都可以取消
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum StockCheckStatusEnum {

    /**
     * 待盘点
     */
    PENDING(1, "待盘点"),

    /**
     * 盘点中
     */
    CHECKING(2, "盘点中"),

    /**
     * 待审核
     */
    PENDING_AUDIT(3, "待审核"),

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

    StockCheckStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，未找到返回null
     */
    public static StockCheckStatusEnum getByCode(int code) {
        for (StockCheckStatusEnum status : values()) {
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
        return this == PENDING;
    }

    /**
     * 判断是否可以开始盘点
     *
     * @return true-可开始，false-不可开始
     */
    public boolean canStart() {
        return this == PENDING;
    }

    /**
     * 判断是否可以盘点
     *
     * @return true-可盘点，false-不可盘点
     */
    public boolean canCheck() {
        return this == CHECKING;
    }

    /**
     * 判断是否可以提交审核
     *
     * @return true-可提交，false-不可提交
     */
    public boolean canSubmit() {
        return this == CHECKING;
    }

    /**
     * 判断是否可以审核
     *
     * @return true-可审核，false-不可审核
     */
    public boolean canAudit() {
        return this == PENDING_AUDIT;
    }

    /**
     * 判断是否可以取消
     *
     * @return true-可取消，false-不可取消
     */
    public boolean canCancel() {
        return this == PENDING || this == CHECKING;
    }

    /**
     * 判断是否可以删除
     *
     * @return true-可删除，false-不可删除
     */
    public boolean canDelete() {
        return this == PENDING;
    }
}
