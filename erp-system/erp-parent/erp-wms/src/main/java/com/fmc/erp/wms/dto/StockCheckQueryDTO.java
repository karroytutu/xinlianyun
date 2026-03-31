package com.fmc.erp.wms.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 盘点单查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StockCheckQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 盘点单号（模糊查询）
     */
    private String checkNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 盘点类型：1-全盘 2-抽盘 3-循环盘
     */
    private Integer checkType;

    /**
     * 状态：1-待盘点 2-盘点中 3-待审核 4-已完成 5-已取消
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
