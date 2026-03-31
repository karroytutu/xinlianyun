package com.fmc.erp.order.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * C端订单详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppOrderDetailVO implements Serializable {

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
     * 优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 实付金额
     */
    private BigDecimal payableAmount;

    /**
     * 运费
     */
    private BigDecimal deliveryFee;

    /**
     * 商品种数
     */
    private Integer itemCount;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 收货人姓名
     */
    private String receiverName;

    /**
     * 收货人电话
     */
    private String receiverPhone;

    /**
     * 收货地址
     */
    private String receiverAddress;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String district;

    /**
     * 备注
     */
    private String remark;

    /**
     * 取消原因（订单取消时）
     */
    private String cancelReason;

    /**
     * 订单明细列表
     */
    private List<AppOrderItemVO> items;
}
