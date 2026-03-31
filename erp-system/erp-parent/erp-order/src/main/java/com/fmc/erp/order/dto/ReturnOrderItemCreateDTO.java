package com.fmc.erp.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 退换货订单明细创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReturnOrderItemCreateDTO {

    private Long orderItemId;

    @NotNull(message = "SKU ID不能为空")
    private Long skuId;

    @NotNull(message = "数量不能为空")
    @DecimalMin(value = "0.01", message = "数量必须大于0")
    private BigDecimal quantity;

    private BigDecimal unitPrice;

    private BigDecimal amount;
}
