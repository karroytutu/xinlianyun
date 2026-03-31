package com.fmc.erp.order.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 采购订单查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PurchaseOrderQueryDTO extends PageQuery {

    private String orderNo;

    private Long supplierId;

    private String supplierName;

    private Long warehouseId;

    private Integer orderStatus;

    private String startDate;

    private String endDate;
}
