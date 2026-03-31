package com.fmc.erp.common.dto.wms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配送单DTO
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
public class DeliveryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 配送单ID
     */
    private Long id;

    /**
     * 配送单号
     */
    private String deliveryNo;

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
     * 出库单编号
     */
    private String outboundNo;

    /**
     * 状态（1-待发货 2-配送中 3-已送达 4-签收异常）
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 配送地址
     */
    private String destination;

    /**
     * 配送员姓名
     */
    private String deliveryPerson;

    /**
     * 配送员电话
     */
    private String deliveryPhone;

    /**
     * 配送总数量
     */
    private BigDecimal totalQty;

    /**
     * 签收数量
     */
    private BigDecimal signedQty;

    /**
     * 发货时间
     */
    private LocalDateTime shippedAt;

    /**
     * 送达时间
     */
    private LocalDateTime deliveredAt;
}
