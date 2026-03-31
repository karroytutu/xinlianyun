package com.fmc.erp.order.dto.internal;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 退货订单精简信息DTO（供内部服务调用）
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InternalReturnOrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 退货订单ID
     */
    private Long id;

    /**
     * 退货单号
     */
    private String returnNo;

    /**
     * 退货类型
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
     * 客户名称
     */
    private String customerName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 退货状态
     */
    private Integer returnStatus;

    /**
     * 退货金额
     */
    private BigDecimal returnAmount;

    /**
     * 退款金额
     */
    private BigDecimal refundAmount;

    /**
     * 退款状态
     */
    private Integer refundStatus;

    /**
     * 退货明细列表
     */
    private List<InternalReturnOrderItemDTO> items;
}
