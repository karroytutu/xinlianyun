package com.fmc.erp.report.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.client.CashflowDTO;
import com.fmc.erp.report.dto.client.PayableStatisticsDTO;
import com.fmc.erp.report.dto.client.ReceivableStatisticsDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Finance服务Feign Client
 * <p>
 * 用于report-svc调用finance-svc获取财务统计数据
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "finance-svc", contextId = "reportFinanceClient")
public interface ReportFinanceClient {

    /**
     * 获取应收统计
     *
     * @param customerId 客户ID（可选）
     * @param asOfDate   截止日期（可选）
     * @return 应收统计数据
     */
    @GetMapping("/finance/internal/v1/receivables/statistics")
    Result<ReceivableStatisticsDTO> getReceivableStatistics(
            @RequestParam(value = "customerId", required = false) Long customerId,
            @RequestParam(value = "asOfDate", required = false) String asOfDate);

    /**
     * 获取应付统计
     *
     * @param supplierId 供应商ID（可选）
     * @param asOfDate   截止日期（可选）
     * @return 应付统计数据
     */
    @GetMapping("/finance/internal/v1/payables/statistics")
    Result<PayableStatisticsDTO> getPayableStatistics(
            @RequestParam(value = "supplierId", required = false) Long supplierId,
            @RequestParam(value = "asOfDate", required = false) String asOfDate);

    /**
     * 获取现金流
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 现金流数据
     */
    @GetMapping("/finance/internal/v1/cashflow")
    Result<CashflowDTO> getCashflow(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate);
}
