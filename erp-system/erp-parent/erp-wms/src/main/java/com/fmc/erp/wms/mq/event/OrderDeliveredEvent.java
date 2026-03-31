package com.fmc.erp.wms.mq.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单签收事件
 * <p>
 * Topic: {env}_order_delivered
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDeliveredEvent implements Serializable {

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
     * 配送单ID
     */
    private Long deliveryId;

    /**
     * 配送单号
     */
    private String deliveryNo;

    /**
     * 签收数量
     */
    private BigDecimal signedQty;

    /**
     * 签收人
     */
    private String signedBy;

    /**
     * 是否异常签收
     */
    private Boolean isException;

    /**
     * 签收备注
     */
    private String signRemark;

    /**
     * 签收时间
     */
    private LocalDateTime signedAt;
}
