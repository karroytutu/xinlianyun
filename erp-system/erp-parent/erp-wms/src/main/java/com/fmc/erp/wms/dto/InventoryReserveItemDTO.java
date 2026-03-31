package com.fmc.erp.wms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 库存预留明细DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InventoryReserveItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    @NotNull(message = "SKU ID不能为空")
    private Long skuId;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 预留数量
     * <p>
     * 使用 @JsonProperty("quantity") 注解以兼容 Feign 客户端发送的 JSON 字段名
     * </p>
     */
    @JsonProperty("quantity")
    @NotNull(message = "预留数量不能为空")
    private BigDecimal reservedQty;
}
