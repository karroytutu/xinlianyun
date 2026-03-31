package com.fmc.erp.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 采购订单创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PurchaseOrderCreateDTO {

    @NotNull(message = "供应商ID不能为空")
    private Long supplierId;

    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    private LocalDate orderDate;

    private LocalDate expectedArrivalDate;

    private String remark;

    @NotEmpty(message = "订单明细不能为空")
    @Valid
    private List<PurchaseOrderItemCreateDTO> items;
}
