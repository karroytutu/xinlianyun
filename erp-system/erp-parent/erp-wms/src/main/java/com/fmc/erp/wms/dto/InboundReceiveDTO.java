package com.fmc.erp.wms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 入库收货DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InboundReceiveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    @NotNull(message = "入库单ID不能为空")
    private Long inboundId;

    /**
     * 收货明细列表
     */
    @NotEmpty(message = "收货明细不能为空")
    @Valid
    private List<InboundReceiveItemDTO> items;

    /**
     * 收货明细项DTO
     */
    @Data
    public static class InboundReceiveItemDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 入库明细ID
         */
        @NotNull(message = "入库明细ID不能为空")
        private Long itemId;

        /**
         * 收货数量
         */
        @NotNull(message = "收货数量不能为空")
        private BigDecimal receivedQty;

        /**
         * 批次号
         */
        private String batchNo;

        /**
         * 库位编码
         */
        private String locationCode;
    }
}
