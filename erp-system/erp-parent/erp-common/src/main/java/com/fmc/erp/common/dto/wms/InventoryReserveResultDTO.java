package com.fmc.erp.common.dto.wms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 库存预留结果DTO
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
public class InventoryReserveResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 预留ID
     */
    private Long reserveId;

    /**
     * 预留单号
     */
    private String reserveNo;

    /**
     * 预留明细结果
     */
    private List<InventoryReserveItemResultDTO> reserveItems;

    /**
     * 预留明细结果DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventoryReserveItemResultDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * SKU ID
         */
        private Long skuId;

        /**
         * SKU名称
         */
        private String skuName;

        /**
         * 请求数量
         */
        private BigDecimal requestedQty;

        /**
         * 预留数量
         */
        private BigDecimal reservedQty;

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
