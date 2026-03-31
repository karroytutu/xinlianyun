package com.fmc.erp.marketing.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 价格计算请求DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PriceCalculateDTO {

    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    private Long customerLevelId;

    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    @NotEmpty(message = "商品列表不能为空")
    private List<OrderItemDTO> items;

    @NotNull(message = "订单总金额不能为空")
    private BigDecimal totalAmount;

    private BigDecimal memberDiscount;
    private String couponNo;

    /**
     * 订单商品项DTO
     */
    @Data
    public static class OrderItemDTO {
        private Long productId;
        private String productCode;
        private String productName;
        private Integer quantity;
        private BigDecimal originalPrice;
        private BigDecimal specialPrice;
        private BigDecimal amount;
    }
}
