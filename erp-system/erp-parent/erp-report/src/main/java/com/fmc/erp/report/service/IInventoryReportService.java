package com.fmc.erp.report.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.report.dto.InventoryQueryDTO;
import com.fmc.erp.report.vo.*;

/**
 * 库存报表服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IInventoryReportService {

    /**
     * 库存统计
     *
     * @param query 查询条件
     * @return 库存统计
     */
    InventoryStatisticsVO getStatistics(InventoryQueryDTO query);

    /**
     * 库存预警
     *
     * @param query 查询条件
     * @return 库存预警分页数据
     */
    PageResult<InventoryAlertVO> getAlerts(InventoryQueryDTO query);

    /**
     * 库存周转
     *
     * @param query 查询条件
     * @return 库存周转数据
     */
    InventoryTurnoverVO getTurnover(InventoryQueryDTO query);

    /**
     * 仓库汇总
     *
     * @param query 查询条件
     * @return 仓库汇总
     */
    WarehouseSummaryVO getWarehouseSummary(InventoryQueryDTO query);
}
