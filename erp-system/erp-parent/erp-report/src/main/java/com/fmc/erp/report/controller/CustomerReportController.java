package com.fmc.erp.report.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.CustomerQueryDTO;
import com.fmc.erp.report.service.ICustomerReportService;
import com.fmc.erp.report.vo.CustomerAnalysisVO;
import com.fmc.erp.report.vo.CustomerCreditVO;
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
 * 客户报表控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/report/v1/customer")
@RequiredArgsConstructor
@Validated
public class CustomerReportController {

    private final ICustomerReportService customerReportService;

    /**
     * 客户分析
     *
     * @param startDate     开始日期
     * @param endDate       结束日期
     * @param customerLevel 客户等级
     * @param page          页码
     * @param size          每页条数
     * @return 客户分析
     */
    @GetMapping("/analysis")
    public Result<PageResult<CustomerAnalysisVO>> getAnalysis(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "customerLevel", required = false) String customerLevel,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "20") Integer size) {
        log.info("客户分析查询: startDate={}, endDate={}, customerLevel={}, page={}, size={}",
                startDate, endDate, customerLevel, page, size);

        CustomerQueryDTO query = new CustomerQueryDTO();
        query.setStartDate(startDate.toString());
        query.setEndDate(endDate.toString());
        query.setCustomerLevel(customerLevel);
        query.setPage(page);
        query.setSize(size);

        PageResult<CustomerAnalysisVO> result = customerReportService.getAnalysis(query);
        return Result.success(result);
    }

    /**
     * 客户信用分析
     *
     * @param customerId 客户ID
     * @param alertType  预警类型
     * @return 客户信用分析
     */
    @GetMapping("/credit-analysis")
    public Result<CustomerCreditVO> getCreditAnalysis(
            @RequestParam(value = "customerId", required = false) Long customerId,
            @RequestParam(value = "alertType", required = false) String alertType) {
        log.info("客户信用分析查询: customerId={}, alertType={}", customerId, alertType);

        CustomerQueryDTO query = new CustomerQueryDTO();
        query.setCustomerId(customerId);
        query.setAlertType(alertType);

        CustomerCreditVO vo = customerReportService.getCreditAnalysis(query);
        return Result.success(vo);
    }
}
