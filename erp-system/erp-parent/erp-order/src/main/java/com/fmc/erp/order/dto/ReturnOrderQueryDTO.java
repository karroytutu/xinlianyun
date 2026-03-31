package com.fmc.erp.order.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 退换货订单查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReturnOrderQueryDTO extends PageQuery {

    private String returnNo;

    private Long customerId;

    private String originalOrderNo;

    private Integer returnType;

    private Integer returnStatus;

    private String startDate;

    private String endDate;
}
