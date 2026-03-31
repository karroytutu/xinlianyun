package com.fmc.erp.order.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 退货入库DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReturnReceiveDTO implements Serializable {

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
         * 退货明细ID
         */
        private Long returnItemId;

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
