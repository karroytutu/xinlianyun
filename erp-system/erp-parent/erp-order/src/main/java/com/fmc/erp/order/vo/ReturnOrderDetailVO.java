package com.fmc.erp.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 退换货订单详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReturnOrderDetailVO {

    private Long id;

    private String returnNo;

    private Integer returnType;

    private String returnTypeName;

    private Long originalOrderId;

    private String originalOrderNo;

    private Long customerId;

    private String customerName;

    private Long warehouseId;

    private String warehouseName;

    private Integer returnStatus;

    private String returnStatusName;

    private String returnReason;

    private BigDecimal returnAmount;

    private BigDecimal refundAmount;

    private Integer refundStatus;

    private LocalDateTime applyTime;

    private LocalDateTime approvalTime;

    private LocalDateTime receiveTime;

    private LocalDateTime completeTime;

    private String remark;

    private List<ReturnOrderItemVO> items;
}
