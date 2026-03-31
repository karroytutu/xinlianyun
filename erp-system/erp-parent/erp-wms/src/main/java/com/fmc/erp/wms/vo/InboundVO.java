package com.fmc.erp.wms.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 入库单列表VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InboundVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    private Long id;

    /**
     * 入库单号
     */
    private String inboundNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 入库类型：1-采购入库 2-退货入库 3-调拨入库
     */
    private Integer inboundType;

    /**
     * 入库类型名称
     */
    private String inboundTypeName;

    /**
     * 来源单据编号
     */
    private String sourceNo;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 状态：1-草稿 2-待收货 3-收货中 4-已完成 5-已取消
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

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
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;
}
