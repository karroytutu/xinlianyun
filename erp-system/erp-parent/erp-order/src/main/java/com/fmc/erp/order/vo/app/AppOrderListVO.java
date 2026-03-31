package com.fmc.erp.order.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * C端订单列表VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppOrderListVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单状态
     */
    private Integer status;

    /**
     * 订单状态名称
     */
    private String statusName;

    /**
     * 商品总金额
     */
    private BigDecimal totalAmount;

    /**
     * 实付金额
     */
    private BigDecimal payableAmount;

    /**
     * 商品种数
     */
    private Integer itemCount;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 第一件商品名称
     */
    private String firstItemName;

    /**
     * 第一件商品图片
     */
    private String firstItemImage;
}
