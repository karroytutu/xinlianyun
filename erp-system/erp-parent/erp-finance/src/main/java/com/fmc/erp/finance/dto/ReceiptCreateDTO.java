package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 收款单创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceiptCreateDTO {

    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    @NotNull(message = "收款类型不能为空")
    private Integer receiptType;

    @NotNull(message = "收款方式不能为空")
    private Integer receiptMethod;

    private Long accountId;

    private String accountName;

    @NotNull(message = "收款金额不能为空")
    @DecimalMin(value = "0.01", message = "收款金额必须大于0")
    private BigDecimal totalAmount;

    @NotNull(message = "收款日期不能为空")
    private String receiptDate;

    private String remark;

    private List<ReceiptItemDTO> items;
}
