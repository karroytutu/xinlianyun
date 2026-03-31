package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购订单实体
 * <p>
 * 对应数据库表：ord_purchase_order
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_purchase_order")
public class OrdPurchaseOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 采购单号
     */
    private String orderNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称（冗余）
     */
    private String supplierName;

    /**
     * 入库仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余）
     */
    private String warehouseName;

    /**
     * 采购员ID
     */
    private Long buyerId;

    /**
     * 采购员姓名（冗余）
     */
    private String buyerName;

    /**
     * 订单日期
     */
    private LocalDate orderDate;

    /**
     * 预计到货日期
     */
    private LocalDate expectedArrivalDate;

    /**
     * 订单状态：1-草稿 2-已提交 3-已确认 4-部分入库 5-已完成 6-已取消
     */
    private Integer orderStatus;

    /**
     * 支付状态：1-未支付 2-部分支付 3-已支付
     */
    private Integer paymentStatus;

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
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 实际金额
     */
    private BigDecimal actualAmount;

    /**
     * 已付金额
     */
    private BigDecimal paidAmount;

    /**
     * 应付金额
     */
    private BigDecimal payableAmount;

    /**
     * 已入库数量
     */
    private BigDecimal receivedQuantity;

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
     * 备注
     */
    private String remark;
}
