package com.fmc.erp.common.dto.wms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 库存扣减结果DTO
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
public class InventoryDeductResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 扣减明细结果
     */
    private List<InventoryDeductItemResultDTO> deductItems;

    /**
     * 扣减明细结果DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventoryDeductItemResultDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * SKU ID
         */
        private Long skuId;

        /**
         * 扣减数量
         */
        private BigDecimal deductQty;

        /**
         * 是否成功
         */
        private Boolean success;

        /**
         * 失败原因
         */
        private String failReason;
    }
}
