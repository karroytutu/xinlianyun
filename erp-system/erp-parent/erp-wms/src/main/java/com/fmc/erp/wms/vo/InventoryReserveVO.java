package com.fmc.erp.wms.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存预留VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InventoryReserveVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 预留ID
     */
    private Long id;

    /**
     * 预留单号
     */
    private String reserveNo;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 状态：1-已预留 2-已扣减 3-已释放 4-已过期
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 预留总数量
     */
    private BigDecimal totalQty;

    /**
     * 已扣减数量
     */
    private BigDecimal deductedQty;

    /**
     * 已释放数量
     */
    private BigDecimal releasedQty;

    /**
     * 预留时间
     */
    private LocalDateTime reservedAt;

    /**
     * 过期时间
     */
    private LocalDateTime expireAt;
}
