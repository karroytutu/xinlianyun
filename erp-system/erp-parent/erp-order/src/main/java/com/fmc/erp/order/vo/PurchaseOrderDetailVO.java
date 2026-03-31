package com.fmc.erp.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购订单详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PurchaseOrderDetailVO {

    private Long id;

    private String orderNo;

    private Long supplierId;

    private String supplierName;

    private Long warehouseId;

    private String warehouseName;

    private Long buyerId;

    private String buyerName;

    private LocalDate orderDate;

    private LocalDate expectedArrivalDate;

    private Integer orderStatus;

    private String orderStatusName;

    private Integer paymentStatus;

    private String paymentStatusName;

    private Integer itemCount;

    private BigDecimal totalQuantity;

    private BigDecimal orderAmount;

    private BigDecimal taxAmount;

    private BigDecimal actualAmount;

    private BigDecimal paidAmount;

    private BigDecimal payableAmount;

    private BigDecimal receivedQuantity;

    private Integer approvalStatus;

    private String approvalStatusName;

    private Long approvalBy;

    private String approvalByName;

    private LocalDateTime approvalTime;

    private String approvalRemark;

    private String remark;

    private LocalDateTime createdAt;

    private Long createdBy;

    private String createdByName;

    private LocalDateTime updatedAt;

    private Long updatedBy;

    private String updatedByName;

    private List<PurchaseOrderItemVO> items;
}
