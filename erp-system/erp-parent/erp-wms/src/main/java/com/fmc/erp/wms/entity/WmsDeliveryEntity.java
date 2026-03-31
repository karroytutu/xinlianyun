package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配送单实体
 * <p>
 * 对应数据库表：wms_delivery
 * 用于管理配送计划和执行信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_delivery")
public class WmsDeliveryEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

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
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余字段）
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
     * 配送员ID
     */
    private Long deliveryPersonId;

    /**
     * 配送员姓名
     */
    private String deliveryPerson;

    /**
     * 配送员电话
     */
    private String deliveryPhone;

    /**
     * 车辆ID
     */
    private Long vehicleId;

    /**
     * 车牌号
     */
    private String vehicleNo;

    /**
     * 状态：1-待发货 2-配送中 3-已送达 4-签收异常
     */
    private Integer status;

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

    /**
     * 签收人
     */
    private String signedBy;

    /**
     * 签收时间
     */
    private LocalDateTime signedAt;

    /**
     * 签收备注
     */
    private String signRemark;

    /**
     * 备注
     */
    private String remark;
}
