package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 出库单实体
 * <p>
 * 对应数据库表：wms_outbound
 * 用于管理出库单主数据信息，支持销售出库、调拨出库、报损出库
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_outbound")
public class WmsOutboundEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 出库单号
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
     * 出库类型：1-销售出库 2-调拨出库 3-报损出库
     */
    private Integer outboundType;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 关联订单编号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余字段）
     */
    private String customerName;

    /**
     * 状态：1-草稿 2-待拣货 3-拣货中 4-待核对 5-已发货 6-配送中 7-已送达 8-已取消
     */
    private Integer status;

    /**
     * 总数量
     */
    private BigDecimal totalQty;

    /**
     * 已拣货数量
     */
    private BigDecimal pickedQty;

    /**
     * 已发货数量
     */
    private BigDecimal shippedQty;

    /**
     * 库存预留ID
     */
    private Long reserveId;

    /**
     * 拣货完成时间
     */
    private LocalDateTime pickedAt;

    /**
     * 发货时间
     */
    private LocalDateTime shippedAt;

    /**
     * 备注
     */
    private String remark;
}
