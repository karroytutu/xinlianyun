package com.fmc.erp.report.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.PurchaseQueryDTO;
import com.fmc.erp.report.service.IPurchaseReportService;
import com.fmc.erp.report.vo.PurchaseStatisticsVO;
import com.fmc.erp.report.vo.SupplierPurchaseSummaryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 采购报表控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/report/v1/purchase")
@RequiredArgsConstructor
@Validated
public class PurchaseReportController {

    private final IPurchaseReportService purchaseReportService;

    /**
     * 采购统计
     *
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param supplierId 供应商ID
     * @param warehouseId 仓库ID
     * @return 采购统计
     */
    @GetMapping("/statistics")
    public Result<PurchaseStatisticsVO> getStatistics(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "supplierId", required = false) Long supplierId,
            @RequestParam(value = "warehouseId", required = false) Long warehouseId) {
        log.info("采购统计查询: startDate={}, endDate={}, supplierId={}, warehouseId={}",
                startDate, endDate, supplierId, warehouseId);

        PurchaseQueryDTO query = new PurchaseQueryDTO();
        query.setStartDate(startDate.toString());
        query.setEndDate(endDate.toString());
        query.setSupplierId(supplierId);
        query.setWarehouseId(warehouseId);

        PurchaseStatisticsVO vo = purchaseReportService.getStatistics(query);
        return Result.success(vo);
    }

    /**
     * 供应商采购汇总
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param page      页码
     * @param size      每页条数
     * @return 供应商采购汇总
     */
    @GetMapping("/supplier-summary")
    public Result<PageResult<SupplierPurchaseSummaryVO>> getSupplierSummary(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        log.info("供应商采购汇总查询: startDate={}, endDate={}, page={}, size={}",
                startDate, endDate, page, size);

        PurchaseQueryDTO query = new PurchaseQueryDTO();
        query.setStartDate(startDate.toString());
        query.setEndDate(endDate.toString());
        query.setPage(page);
        query.setSize(size);

        PageResult<SupplierPurchaseSummaryVO> result = purchaseReportService.getSupplierSummary(query);
        return Result.success(result);
    }
}
