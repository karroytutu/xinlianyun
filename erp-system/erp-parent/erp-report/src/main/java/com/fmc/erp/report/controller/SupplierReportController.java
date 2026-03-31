package com.fmc.erp.report.controller;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.SupplierQueryDTO;
import com.fmc.erp.report.service.ISupplierReportService;
import com.fmc.erp.report.vo.SupplierAnalysisVO;
import com.fmc.erp.report.vo.SupplierDeliveryVO;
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
 * 供应商报表控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/report/v1/supplier")
@RequiredArgsConstructor
@Validated
public class SupplierReportController {

    private final ISupplierReportService supplierReportService;

    /**
     * 供应商分析
     *
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param supplierId 供应商ID
     * @return 供应商分析
     */
    @GetMapping("/analysis")
    public Result<SupplierAnalysisVO> getAnalysis(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "supplierId", required = false) Long supplierId) {
        log.info("供应商分析查询: startDate={}, endDate={}, supplierId={}",
                startDate, endDate, supplierId);

        SupplierQueryDTO query = new SupplierQueryDTO();
        query.setStartDate(startDate.toString());
        query.setEndDate(endDate.toString());
        query.setSupplierId(supplierId);

        SupplierAnalysisVO vo = supplierReportService.getAnalysis(query);
        return Result.success(vo);
    }

    /**
     * 供应商交付分析
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 供应商交付分析
     */
    @GetMapping("/delivery-analysis")
    public Result<SupplierDeliveryVO> getDeliveryAnalysis(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("供应商交付分析查询: startDate={}, endDate={}", startDate, endDate);

        SupplierQueryDTO query = new SupplierQueryDTO();
        query.setStartDate(startDate.toString());
        query.setEndDate(endDate.toString());

        SupplierDeliveryVO vo = supplierReportService.getDeliveryAnalysis(query);
        return Result.success(vo);
    }
}
