package com.fmc.erp.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退换货订单VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReturnOrderVO {

    private Long id;

    private String returnNo;

    private Integer returnType;

    private String returnTypeName;

    private Long originalOrderId;

    private String originalOrderNo;

    private Long customerId;

    private String customerName;

    private Integer returnStatus;

    private String returnStatusName;

    private BigDecimal returnAmount;

    private BigDecimal refundAmount;

    private Integer refundStatus;

    private LocalDateTime applyTime;

    private String returnReason;
}
