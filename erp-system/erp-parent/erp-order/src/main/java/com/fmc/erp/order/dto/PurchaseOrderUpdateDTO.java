package com.fmc.erp.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 采购订单更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PurchaseOrderUpdateDTO {

    private Long warehouseId;

    private LocalDate expectedArrivalDate;

    private String remark;

    @NotEmpty(message = "订单明细不能为空")
    @Valid
    private List<PurchaseOrderItemCreateDTO> items;
}
