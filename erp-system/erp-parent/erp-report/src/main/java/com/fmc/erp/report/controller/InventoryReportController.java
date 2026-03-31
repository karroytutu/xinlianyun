package com.fmc.erp.report.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.InventoryQueryDTO;
import com.fmc.erp.report.service.IInventoryReportService;
import com.fmc.erp.report.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存报表控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/report/v1/inventory")
@RequiredArgsConstructor
public class InventoryReportController {

    private final IInventoryReportService inventoryReportService;

    @GetMapping("/statistics")
    public Result<InventoryStatisticsVO> getStatistics(
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String productCode) {
        log.info("查询库存统计");
        InventoryQueryDTO query = new InventoryQueryDTO();
        query.setWarehouseId(warehouseId);
        query.setCategoryId(categoryId);
        query.setProductCode(productCode);
        return Result.success(inventoryReportService.getStatistics(query));
    }

    @GetMapping("/alerts")
    public Result<PageResult<InventoryAlertVO>> getAlerts(
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String alertType,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        log.info("查询库存预警");
        InventoryQueryDTO query = new InventoryQueryDTO();
        query.setWarehouseId(warehouseId);
        query.setAlertType(alertType);
        query.setPage(page);
        query.setSize(size);
        return Result.success(inventoryReportService.getAlerts(query));
    }

    @GetMapping("/turnover")
    public Result<InventoryTurnoverVO> getTurnover(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long categoryId) {
        log.info("查询库存周转");
        InventoryQueryDTO query = new InventoryQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setWarehouseId(warehouseId);
        query.setCategoryId(categoryId);
        return Result.success(inventoryReportService.getTurnover(query));
    }

    @GetMapping("/warehouse-summary")
    public Result<WarehouseSummaryVO> getWarehouseSummary(
            @RequestParam(required = false) Long warehouseId) {
        log.info("查询仓库汇总");
        InventoryQueryDTO query = new InventoryQueryDTO();
        query.setWarehouseId(warehouseId);
        return Result.success(inventoryReportService.getWarehouseSummary(query));
    }
}
