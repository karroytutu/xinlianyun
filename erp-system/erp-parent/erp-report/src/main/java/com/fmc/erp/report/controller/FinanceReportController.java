package com.fmc.erp.report.controller;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.FinanceQueryDTO;
import com.fmc.erp.report.service.IFinanceReportService;
import com.fmc.erp.report.vo.CashflowVO;
import com.fmc.erp.report.vo.FinanceIncomeExpenseVO;
import com.fmc.erp.report.vo.PayableAgingVO;
import com.fmc.erp.report.vo.ReceivableAgingVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 财务报表控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/report/v1/finance")
@RequiredArgsConstructor
public class FinanceReportController {

    private final IFinanceReportService financeReportService;

    @GetMapping("/income-expense")
    public Result<FinanceIncomeExpenseVO> getIncomeExpense(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false, defaultValue = "all") String type) {
        log.info("查询财务收支");
        FinanceQueryDTO query = new FinanceQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setType(type);
        return Result.success(financeReportService.getIncomeExpense(query));
    }

    @GetMapping("/receivable-aging")
    public Result<ReceivableAgingVO> getReceivableAging(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String asOfDate) {
        log.info("查询应收账龄");
        FinanceQueryDTO query = new FinanceQueryDTO();
        query.setCustomerId(customerId);
        query.setAsOfDate(asOfDate);
        return Result.success(financeReportService.getReceivableAging(query));
    }

    @GetMapping("/payable-aging")
    public Result<PayableAgingVO> getPayableAging(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String asOfDate) {
        log.info("查询应付账龄");
        FinanceQueryDTO query = new FinanceQueryDTO();
        query.setSupplierId(supplierId);
        query.setAsOfDate(asOfDate);
        return Result.success(financeReportService.getPayableAging(query));
    }

    @GetMapping("/cashflow")
    public Result<CashflowVO> getCashflow(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        log.info("查询现金流");
        FinanceQueryDTO query = new FinanceQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        return Result.success(financeReportService.getCashflow(query));
    }
}
