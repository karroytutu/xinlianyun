package com.fmc.erp.wms.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配送单列表VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class DeliveryVO implements Serializable {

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
     * 出库单编号
     */
    private String outboundNo;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 客户电话
     */
    private String customerPhone;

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
     * 车牌号
     */
    private String vehicleNo;

    /**
     * 状态：1-待发货 2-配送中 3-已送达 4-签收异常
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 配送总数量
     */
    private BigDecimal totalQty;

    /**
     * 发货时间
     */
    private LocalDateTime shippedAt;

    /**
     * 送达时间
     */
    private LocalDateTime deliveredAt;

    /**
     * 签收数量
     */
    private BigDecimal signedQty;
}
