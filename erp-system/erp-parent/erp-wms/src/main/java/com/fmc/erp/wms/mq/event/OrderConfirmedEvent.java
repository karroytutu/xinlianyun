package com.fmc.erp.wms.mq.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单确认事件
 * <p>
 * Topic: {env}_order_confirmed
 * 消费者: wms-svc
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderConfirmedEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 订单明细
     */
    private List<OrderConfirmedItem> items;

    /**
     * 事件时间
     */
    private LocalDateTime eventTime;

    /**
     * 订单确认明细项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderConfirmedItem implements Serializable {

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
         * 数量
         */
        private BigDecimal quantity;
    }
}
