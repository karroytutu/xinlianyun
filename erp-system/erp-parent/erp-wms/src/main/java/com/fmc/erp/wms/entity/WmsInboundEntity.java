package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 入库单实体
 * <p>
 * 对应数据库表：wms_inbound
 * 用于管理入库单主数据信息，支持采购入库、退货入库、调拨入库
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_inbound")
public class WmsInboundEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 入库单号
     */
    private String inboundNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 入库类型：1-采购入库 2-退货入库 3-调拨入库
     */
    private Integer inboundType;

    /**
     * 来源单据ID
     */
    private Long sourceId;

    /**
     * 来源单据编号
     */
    private String sourceNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称（冗余字段）
     */
    private String supplierName;

    /**
     * 状态：1-草稿 2-待收货 3-收货中 4-已完成 5-已取消
     */
    private Integer status;

    /**
     * 预期总数量
     */
    private BigDecimal totalQty;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 已收货数量
     */
    private BigDecimal receivedQty;

    /**
     * 最后收货时间
     */
    private LocalDateTime receivedAt;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 备注
     */
    private String remark;
}
