package com.fmc.erp.wms.mq.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 入库完成事件
 * <p>
 * Topic: {env}_inbound_completed
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InboundCompletedEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    private Long inboundId;

    /**
     * 入库单号
     */
    private String inboundNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 入库类型（1-采购 2-退货 3-调拨）
     */
    private Integer inboundType;

    /**
     * 来源单据ID
     */
    private Long sourceId;

    /**
     * 来源单据编号
     */
    private String sourceNo;

    /**
     * 总数量
     */
    private BigDecimal totalQty;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 入库明细
     */
    private List<InboundItem> items;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 入库明细项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InboundItem implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * SKU ID
         */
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
         * 批次号
         */
        private String batchNo;

        /**
         * 数量
         */
        private BigDecimal quantity;

        /**
         * 单价
         */
        private BigDecimal unitPrice;

        /**
         * 金额
         */
        private BigDecimal amount;

        /**
         * 生产日期
         */
        private LocalDate productionDate;

        /**
         * 有效期至
         */
        private LocalDate expiryDate;
    }
}
