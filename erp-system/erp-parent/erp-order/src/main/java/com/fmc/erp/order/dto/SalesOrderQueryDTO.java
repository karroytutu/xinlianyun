package com.fmc.erp.order.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 销售订单查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SalesOrderQueryDTO extends PageQuery {

    private String orderNo;

    private Long customerId;

    private String customerName;

    private Long salespersonId;

    private Long warehouseId;

    private Integer orderStatus;

    private Integer paymentStatus;

    private Integer deliveryStatus;

    private String startDate;

    private String endDate;

    private Integer source;
}
