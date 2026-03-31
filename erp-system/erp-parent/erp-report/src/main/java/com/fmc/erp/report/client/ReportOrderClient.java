package com.fmc.erp.report.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.client.PurchaseStatisticsDTO;
import com.fmc.erp.report.dto.client.SalesStatisticsDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Order服务Feign Client
 * <p>
 * 用于report-svc调用order-svc获取订单统计数据
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "order-svc", contextId = "reportOrderClient")
public interface ReportOrderClient {

    /**
     * 获取销售订单统计
     *
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @param warehouseId 仓库ID（可选）
     * @param customerId  客户ID（可选）
     * @return 销售统计数据
     */
    @GetMapping("/order/internal/v1/sales-orders/statistics")
    Result<SalesStatisticsDTO> getSalesStatistics(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam(value = "warehouseId", required = false) Long warehouseId,
            @RequestParam(value = "customerId", required = false) Long customerId);

    /**
     * 获取采购订单统计
     *
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param supplierId 供应商ID（可选）
     * @param warehouseId 仓库ID（可选）
     * @return 采购统计数据
     */
    @GetMapping("/order/internal/v1/purchase-orders/statistics")
    Result<PurchaseStatisticsDTO> getPurchaseStatistics(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam(value = "supplierId", required = false) Long supplierId,
            @RequestParam(value = "warehouseId", required = false) Long warehouseId);
}
