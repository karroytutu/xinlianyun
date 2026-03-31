package com.fmc.erp.wms.mq.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单发货事件
 * <p>
 * Topic: {env}_order_shipped
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderShippedEvent implements Serializable {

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
     * 出库单ID
     */
    private Long outboundId;

    /**
     * 配送单ID
     */
    private Long deliveryId;

    /**
     * 配送单号
     */
    private String deliveryNo;

    /**
     * 配送员姓名
     */
    private String deliveryPerson;

    /**
     * 配送员电话
     */
    private String deliveryPhone;

    /**
     * 预计送达时间
     */
    private LocalDateTime estimatedDeliveryTime;

    /**
     * 发货时间
     */
    private LocalDateTime shippedAt;
}
