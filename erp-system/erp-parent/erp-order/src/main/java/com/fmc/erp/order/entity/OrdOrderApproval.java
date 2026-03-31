package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 订单审批记录实体
 * <p>
 * 对应数据库表：ord_order_approval
 * 用于记录订单审批历史
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_order_approval")
public class OrdOrderApproval extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单类型：1-销售订单 2-采购订单 3-退货单
     */
    private Integer orderType;

    /**
     * 审批级别：1-一级审批 2-二级审批
     */
    private Integer approvalLevel;

    /**
     * 审批状态：1-待审批 2-审批通过 3-审批拒绝
     */
    private Integer approvalStatus;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 审批意见
     */
    private String approvalOpinion;

    /**
     * 备注
     */
    private String remark;
}
