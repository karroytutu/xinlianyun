package com.fmc.erp.order.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售订单详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SalesOrderDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 销售员ID
     */
    private Long salespersonId;

    /**
     * 销售员姓名
     */
    private String salespersonName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 订单日期
     */
    private LocalDate orderDate;

    /**
     * 订单状态
     */
    private Integer orderStatus;

    /**
     * 订单状态名称
     */
    private String orderStatusName;

    /**
     * 支付状态
     */
    private Integer paymentStatus;

    /**
     * 支付状态名称
     */
    private String paymentStatusName;

    /**
     * 配送状态
     */
    private Integer deliveryStatus;

    /**
     * 配送状态名称
     */
    private String deliveryStatusName;

    /**
     * 明细数量
     */
    private Integer itemCount;

    /**
     * 总数量
     */
    private BigDecimal totalQuantity;

    /**
     * 订单金额
     */
    private BigDecimal orderAmount;

    /**
     * 折扣金额
     */
    private BigDecimal discountAmount;

    /**
     * 实际金额
     */
    private BigDecimal actualAmount;

    /**
     * 已付金额
     */
    private BigDecimal paidAmount;

    /**
     * 应收金额
     */
    private BigDecimal receivableAmount;

    /**
     * 配送费
     */
    private BigDecimal deliveryFee;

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
     * 预计送达日期
     */
    private LocalDate expectedDeliveryDate;

    /**
     * 实际送达时间
     */
    private LocalDateTime actualDeliveryTime;

    /**
     * 审批状态
     */
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    private String approvalStatusName;

    /**
     * 订单来源
     */
    private Integer source;

    /**
     * 订单来源名称
     */
    private String sourceName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 创建人姓名
     */
    private String createdByName;

    /**
     * 订单明细列表
     */
    private List<SalesOrderItemVO> items;
}
