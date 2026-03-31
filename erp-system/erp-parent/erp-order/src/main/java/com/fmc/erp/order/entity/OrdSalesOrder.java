package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售订单实体
 * <p>
 * 对应数据库表：ord_sales_order
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_sales_order")
public class OrdSalesOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余）
     */
    private String customerName;

    /**
     * 销售员ID
     */
    private Long salespersonId;

    /**
     * 销售员姓名（冗余）
     */
    private String salespersonName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余）
     */
    private String warehouseName;

    /**
     * 订单日期
     */
    private LocalDate orderDate;

    /**
     * 订单状态：1-草稿 2-已提交 3-已确认 4-仓库处理中 5-已发货 6-已送达 7-已完成 8-已取消
     */
    private Integer orderStatus;

    /**
     * 支付状态：1-未支付 2-部分支付 3-已支付
     */
    private Integer paymentStatus;

    /**
     * 配送状态：1-待配送 2-配送中 3-已送达
     */
    private Integer deliveryStatus;

    /**
     * 商品种类数
     */
    private Integer itemCount;

    /**
     * 商品总数量
     */
    private BigDecimal totalQuantity;

    /**
     * 订单金额
     */
    private BigDecimal orderAmount;

    /**
     * 优惠金额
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
     * 运费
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
     * 审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝
     */
    private Integer approvalStatus;

    /**
     * 审批人ID
     */
    private Long approvalBy;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 审批备注
     */
    private String approvalRemark;

    /**
     * 订单来源：1-PC端 2-移动端 3-小程序 4-API
     */
    private Integer source;

    /**
     * 外部订单号
     */
    private String externalOrderNo;

    /**
     * 关联促销活动ID
     */
    private Long promotionId;

    /**
     * 关联优惠券ID
     */
    private Long couponId;

    /**
     * 备注
     */
    private String remark;
}
