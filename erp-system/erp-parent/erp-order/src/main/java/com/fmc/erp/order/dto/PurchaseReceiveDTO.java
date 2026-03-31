package com.fmc.erp.order.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 采购入库DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PurchaseReceiveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入库明细列表
     */
    private List<ReceiveItemDTO> items;

    /**
     * 入库明细
     */
    @Data
    public static class ReceiveItemDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 订单明细ID
         */
        private Long orderItemId;

        /**
         * 入库数量
         */
        private BigDecimal receivedQuantity;

        /**
         * 备注
         */
        private String remark;
    }
}
