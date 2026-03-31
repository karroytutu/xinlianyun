package com.fmc.erp.common.dto.wms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存预留请求DTO
 * <p>
 * 供服务间调用使用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReserveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 订单编号
     */
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * 预留明细列表
     */
    @NotEmpty(message = "预留明细不能为空")
    @Valid
    private List<InventoryReserveItemDTO> items;

    /**
     * 预留类型（1-订单预留 2-调拨预留 3-其他）
     */
    private Integer reserveType = 1;

    /**
     * 过期时间
     */
    private LocalDateTime expireAt;

    /**
     * 预留明细项DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventoryReserveItemDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * SKU ID
         */
        @NotNull(message = "SKU ID不能为空")
        private Long skuId;

        /**
         * 预留数量
         */
        @NotNull(message = "预留数量不能为空")
        private BigDecimal quantity;
    }
}
