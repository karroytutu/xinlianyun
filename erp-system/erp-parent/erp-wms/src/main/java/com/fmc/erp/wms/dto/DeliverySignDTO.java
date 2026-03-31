package com.fmc.erp.wms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 配送签收DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class DeliverySignDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 配送单ID
     */
    @NotNull(message = "配送单ID不能为空")
    private Long deliveryId;

    /**
     * 签收数量
     */
    @NotNull(message = "签收数量不能为空")
    @DecimalMin(value = "0.0001", message = "签收数量必须大于0")
    private BigDecimal signedQty;

    /**
     * 签收人
     */
    @NotBlank(message = "签收人不能为空")
    private String signedBy;

    /**
     * 签收备注
     */
    private String signRemark;

    /**
     * 是否异常签收
     */
    private Boolean exceptionFlag;
}
