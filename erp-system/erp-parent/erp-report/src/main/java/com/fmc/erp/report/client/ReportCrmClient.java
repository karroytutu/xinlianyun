package com.fmc.erp.report.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.client.CustomerStatisticsDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * CRM服务Feign Client
 * <p>
 * 用于report-svc调用crm-svc获取客户统计数据
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "crm-svc", contextId = "reportCrmClient")
public interface ReportCrmClient {

    /**
     * 获取客户统计
     *
     * @param startDate    开始日期
     * @param endDate      结束日期
     * @param customerLevel 客户等级（可选）
     * @return 客户统计数据
     */
    @GetMapping("/crm/internal/v1/customers/statistics")
    Result<CustomerStatisticsDTO> getCustomerStatistics(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam(value = "customerLevel", required = false) String customerLevel);
}
