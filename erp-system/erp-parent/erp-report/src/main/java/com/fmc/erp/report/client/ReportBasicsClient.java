package com.fmc.erp.report.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.client.SupplierStatisticsDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Basics服务Feign Client
 * <p>
 * 用于report-svc调用basics-svc获取基础资料统计数据
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "basics-svc", contextId = "reportBasicsClient")
public interface ReportBasicsClient {

    /**
     * 获取供应商统计
     *
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param supplierId 供应商ID（可选）
     * @return 供应商统计数据
     */
    @GetMapping("/basics/internal/v1/suppliers/statistics")
    Result<SupplierStatisticsDTO> getSupplierStatistics(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam(value = "supplierId", required = false) Long supplierId);
}
