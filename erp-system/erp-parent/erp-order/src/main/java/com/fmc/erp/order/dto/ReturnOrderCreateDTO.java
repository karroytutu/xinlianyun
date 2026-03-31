package com.fmc.erp.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 退换货订单创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReturnOrderCreateDTO {

    @NotNull(message = "退货类型不能为空")
    private Integer returnType;

    @NotNull(message = "原订单ID不能为空")
    private Long originalOrderId;

    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    private String returnReason;

    @NotEmpty(message = "退货明细不能为空")
    @Valid
    private List<ReturnOrderItemCreateDTO> items;
}
