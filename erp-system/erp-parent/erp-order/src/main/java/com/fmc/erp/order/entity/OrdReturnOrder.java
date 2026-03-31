package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退换货订单实体
 * <p>
 * 对应数据库表：ord_return_order
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_return_order")
public class OrdReturnOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 退货单号
     */
    private String returnNo;

    /**
     * 退货类型：1-退货 2-换货
     */
    private Integer returnType;

    /**
     * 原订单ID
     */
    private Long originalOrderId;

    /**
     * 原订单号
     */
    private String originalOrderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余）
     */
    private String customerName;

    /**
     * 入库仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余）
     */
    private String warehouseName;

    /**
     * 退货状态：1-待审核 2-审核通过 3-审核拒绝 4-待收货 5-已入库 6-已完成 7-已取消
     */
    private Integer returnStatus;

    /**
     * 退货原因
     */
    private String returnReason;

    /**
     * 退货金额
     */
    private BigDecimal returnAmount;

    /**
     * 退款金额
     */
    private BigDecimal refundAmount;

    /**
     * 退款状态：1-未退款 2-已退款
     */
    private Integer refundStatus;

    /**
     * 申请时间
     */
    private LocalDateTime applyTime;

    /**
     * 审批人ID
     */
    private Long approvalBy;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 审批备注
     */
    private String approvalRemark;

    /**
     * 收货时间
     */
    private LocalDateTime receiveTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 备注
     */
    private String remark;
}
