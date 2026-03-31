package com.fmc.erp.wms.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 出库单详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OutboundDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 出库单ID
     */
    private Long id;

    /**
     * 出库单号
     */
    private String outboundNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 出库类型：1-销售出库 2-调拨出库 3-报损出库
     */
    private Integer outboundType;

    /**
     * 出库类型名称
     */
    private String outboundTypeName;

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
     * 客户名称
     */
    private String customerName;

    /**
     * 状态：1-草稿 2-待拣货 3-拣货中 4-待核对 5-已发货 6-配送中 7-已送达 8-已取消
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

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
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 发货时间
     */
    private LocalDateTime shippedAt;

    /**
     * 出库明细列表
     */
    private List<OutboundItemVO> items;
}
