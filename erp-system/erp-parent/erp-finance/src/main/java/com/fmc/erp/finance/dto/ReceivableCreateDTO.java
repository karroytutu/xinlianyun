package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 应收账款创建DTO（内部接口）
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceivableCreateDTO {

    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    private String customerName;

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    private Long outboundId;

    private String outboundNo;

    @NotNull(message = "应收类型不能为空")
    private Integer receivableType;

    @NotNull(message = "原始金额不能为空")
    @DecimalMin(value = "0.01", message = "原始金额必须大于0")
    private BigDecimal originalAmount;

    @NotBlank(message = "开票日期不能为空")
    private String billingDate;

    @NotBlank(message = "到期日期不能为空")
    private String dueDate;

    private String remark;
}
