package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存预留实体
 * <p>
 * 对应数据库表：wms_inventory_reserve
 * 用于管理订单确认时的库存预留信息，支持库存预占和订单取消时释放
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_inventory_reserve")
public class WmsInventoryReserveEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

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
     * 仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 预留类型：1-订单预留 2-调拨预留 3-其他
     */
    private Integer reserveType;

    /**
     * 状态：1-已预留 2-已扣减 3-已释放 4-已过期
     */
    private Integer status;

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
     * 过期时间
     */
    private LocalDateTime expireAt;

    /**
     * 预留时间
     */
    private LocalDateTime reservedAt;

    /**
     * 扣减时间
     */
    private LocalDateTime deductedAt;

    /**
     * 释放时间
     */
    private LocalDateTime releasedAt;

    /**
     * 释放原因
     */
    private String releaseReason;

    /**
     * 备注
     */
    private String remark;
}
