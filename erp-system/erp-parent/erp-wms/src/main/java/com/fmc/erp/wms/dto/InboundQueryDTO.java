package com.fmc.erp.wms.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 入库单查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InboundQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 入库单号（模糊查询）
     */
    private String inboundNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 入库类型：1-采购入库 2-退货入库 3-调拨入库
     */
    private Integer inboundType;

    /**
     * 状态：1-草稿 2-待收货 3-收货中 4-已完成 5-已取消
     */
    private Integer status;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;
}
