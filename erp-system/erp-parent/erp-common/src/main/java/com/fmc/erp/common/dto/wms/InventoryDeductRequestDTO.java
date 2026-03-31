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
import java.util.List;

/**
 * 库存扣减请求DTO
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
public class InventoryDeductRequestDTO implements Serializable {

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
     * 预留ID
     */
    private Long reserveId;

    /**
     * 扣减明细列表
     */
    @NotEmpty(message = "扣减明细不能为空")
    @Valid
    private List<InventoryDeductItemDTO> items;

    /**
     * 扣减类型（1-出库扣减 2-其他）
     */
    private Integer deductType = 1;

    /**
     * 扣减明细项DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventoryDeductItemDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * SKU ID
         */
        @NotNull(message = "SKU ID不能为空")
        private Long skuId;

        /**
         * 扣减数量
         */
        @NotNull(message = "扣减数量不能为空")
        private BigDecimal quantity;

        /**
         * 批次号
         */
        private String batchNo;
    }
}
