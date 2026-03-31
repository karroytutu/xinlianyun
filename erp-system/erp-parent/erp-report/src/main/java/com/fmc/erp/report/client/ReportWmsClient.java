package com.fmc.erp.report.client;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.client.DeliveryStatisticsDTO;
import com.fmc.erp.report.dto.client.InventoryAlertDTO;
import com.fmc.erp.report.dto.client.InventoryStatisticsDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * WMS服务Feign Client
 * <p>
 * 用于report-svc调用wms-svc获取仓储物流统计数据
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "wms-svc", contextId = "reportWmsClient")
public interface ReportWmsClient {

    /**
     * 获取库存统计
     *
     * @param warehouseId 仓库ID（可选）
     * @param categoryId  分类ID（可选）
     * @param productCode 商品编码（可选）
     * @return 库存统计数据
     */
    @GetMapping("/wms/internal/v1/inventory/statistics")
    Result<InventoryStatisticsDTO> getInventoryStatistics(
            @RequestParam(value = "warehouseId", required = false) Long warehouseId,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "productCode", required = false) String productCode);

    /**
     * 获取库存预警
     *
     * @param warehouseId 仓库ID（可选）
     * @param alertType   预警类型（可选）
     * @param page        页码
     * @param size        每页大小
     * @return 库存预警列表
     */
    @GetMapping("/wms/internal/v1/inventory/alerts")
    Result<PageResult<InventoryAlertDTO>> getInventoryAlerts(
            @RequestParam(value = "warehouseId", required = false) Long warehouseId,
            @RequestParam(value = "alertType", required = false) String alertType,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "20") Integer size);

    /**
     * 获取配送统计
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param vehicleId 车辆ID（可选）
     * @return 配送统计数据
     */
    @GetMapping("/wms/internal/v1/delivery/statistics")
    Result<DeliveryStatisticsDTO> getDeliveryStatistics(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam(value = "vehicleId", required = false) Long vehicleId);
}
