package com.fmc.erp.wms.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 出库单查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OutboundQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 出库单号（模糊查询）
     */
    private String outboundNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 出库类型：1-销售出库 2-调拨出库 3-报损出库
     */
    private Integer outboundType;

    /**
     * 状态：1-草稿 2-待拣货 3-拣货中 4-待核对 5-已发货 6-配送中 7-已送达 8-已取消
     */
    private Integer status;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;
}
