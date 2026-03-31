package com.fmc.erp.wms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 出库拣货DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OutboundPickDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 出库单ID
     */
    @NotNull(message = "出库单ID不能为空")
    private Long outboundId;

    /**
     * 拣货明细列表
     */
    @NotEmpty(message = "拣货明细不能为空")
    @Valid
    private List<OutboundPickItemDTO> items;

    /**
     * 拣货明细项DTO
     */
    @Data
    public static class OutboundPickItemDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 出库明细ID
         */
        @NotNull(message = "出库明细ID不能为空")
        private Long itemId;

        /**
         * 拣货数量
         */
        @NotNull(message = "拣货数量不能为空")
        private BigDecimal pickedQty;

        /**
         * 库位编码
         */
        private String locationCode;
    }
}
