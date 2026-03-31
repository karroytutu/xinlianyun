package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 付款单创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PaymentCreateDTO {

    @NotNull(message = "供应商ID不能为空")
    private Long supplierId;

    @NotNull(message = "付款类型不能为空")
    private Integer paymentType;

    @NotNull(message = "付款方式不能为空")
    private Integer paymentMethod;

    private Long accountId;

    private String accountName;

    @NotNull(message = "付款金额不能为空")
    @DecimalMin(value = "0.01", message = "付款金额必须大于0")
    private BigDecimal totalAmount;

    private String remark;

    private List<PaymentItemDTO> items;
}
