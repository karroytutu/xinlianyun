package com.fmc.erp.wms.mq.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 出库完成事件
 * <p>
 * Topic: {env}_outbound_completed
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboundCompletedEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 出库单ID
     */
    private Long outboundId;

    /**
     * 出库单号
     */
    private String outboundNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 出库类型（1-销售 2-调拨 3-报损）
     */
    private Integer outboundType;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 关联订单编号
     */
    private String orderNo;

    /**
     * 总数量
     */
    private BigDecimal totalQty;

    /**
     * 发货时间
     */
    private LocalDateTime shippedAt;
}
