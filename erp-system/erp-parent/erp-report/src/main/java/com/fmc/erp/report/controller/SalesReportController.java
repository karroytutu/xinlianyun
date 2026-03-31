package com.fmc.erp.report.controller;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.SalesQueryDTO;
import com.fmc.erp.report.service.ISalesReportService;
import com.fmc.erp.report.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 销售报表控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/report/v1/sales")
@RequiredArgsConstructor
public class SalesReportController {

    private final ISalesReportService salesReportService;

    @GetMapping("/daily")
    public Result<SalesDailyVO> getDailyReport(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Long salespersonId,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long customerId) {
        log.info("查询销售日报: date={}", date);
        SalesQueryDTO query = new SalesQueryDTO();
        query.setDate(date);
        query.setSalespersonId(salespersonId);
        query.setWarehouseId(warehouseId);
        query.setCustomerId(customerId);
        return Result.success(salesReportService.getDailyReport(query));
    }

    @GetMapping("/monthly")
    public Result<SalesMonthlyVO> getMonthlyReport(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Long salespersonId,
            @RequestParam(required = false) Long warehouseId) {
        log.info("查询销售月报: year={}, month={}", year, month);
        SalesQueryDTO query = new SalesQueryDTO();
        query.setYear(year);
        query.setMonth(month);
        query.setSalespersonId(salespersonId);
        query.setWarehouseId(warehouseId);
        return Result.success(salesReportService.getMonthlyReport(query));
    }

    @GetMapping("/ranking/customers")
    public Result<SalesRankingVO> getCustomerRanking(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false, defaultValue = "10") Integer limit,
            @RequestParam(required = false, defaultValue = "amount") String sortField,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder) {
        log.info("查询客户销售排行");
        SalesQueryDTO query = new SalesQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setLimit(limit);
        query.setSortField(sortField);
        query.setSortOrder(sortOrder);
        return Result.success(salesReportService.getCustomerRanking(query));
    }

    @GetMapping("/ranking/products")
    public Result<SalesRankingVO> getProductRanking(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        log.info("查询商品销售排行");
        SalesQueryDTO query = new SalesQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setCategoryId(categoryId);
        query.setLimit(limit);
        return Result.success(salesReportService.getProductRanking(query));
    }

    @GetMapping("/salesperson-performance")
    public Result<SalespersonPerformanceVO> getSalespersonPerformance(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) Long organizationId) {
        log.info("查询销售员业绩");
        SalesQueryDTO query = new SalesQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setOrganizationId(organizationId);
        return Result.success(salesReportService.getSalespersonPerformance(query));
    }

    @GetMapping("/trend")
    public Result<SalesTrendVO> getSalesTrend(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false, defaultValue = "day") String granularity,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long customerId) {
        log.info("查询销售趋势");
        SalesQueryDTO query = new SalesQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setGranularity(granularity);
        query.setWarehouseId(warehouseId);
        query.setCustomerId(customerId);
        return Result.success(salesReportService.getSalesTrend(query));
    }
}
