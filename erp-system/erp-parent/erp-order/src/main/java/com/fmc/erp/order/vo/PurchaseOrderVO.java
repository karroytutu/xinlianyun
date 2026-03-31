package com.fmc.erp.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购订单列表VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PurchaseOrderVO {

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

    private BigDecimal actualAmount;

    private BigDecimal paidAmount;

    private BigDecimal payableAmount;

    private Integer approvalStatus;

    private String approvalStatusName;

    private LocalDateTime createdAt;

    private String createdByName;
}
