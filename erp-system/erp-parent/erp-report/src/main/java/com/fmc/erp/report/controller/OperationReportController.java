package com.fmc.erp.report.controller;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.OperationQueryDTO;
import com.fmc.erp.report.service.IOperationReportService;
import com.fmc.erp.report.vo.DashboardVO;
import com.fmc.erp.report.vo.DeliveryEfficiencyVO;
import com.fmc.erp.report.vo.OrderCompletionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营报表控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/report/v1/operation")
@RequiredArgsConstructor
public class OperationReportController {

    private final IOperationReportService operationReportService;

    @GetMapping("/dashboard")
    public Result<DashboardVO> getDashboard(
            @RequestParam(required = false) String date) {
        log.info("查询Dashboard");
        OperationQueryDTO query = new OperationQueryDTO();
        query.setDate(date);
        return Result.success(operationReportService.getDashboard(query));
    }

    @GetMapping("/order-completion")
    public Result<OrderCompletionVO> getOrderCompletion(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false, defaultValue = "day") String granularity) {
        log.info("查询订单完成率");
        OperationQueryDTO query = new OperationQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setGranularity(granularity);
        return Result.success(operationReportService.getOrderCompletion(query));
    }

    @GetMapping("/delivery-efficiency")
    public Result<DeliveryEfficiencyVO> getDeliveryEfficiency(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) Long vehicleId) {
        log.info("查询配送效率");
        OperationQueryDTO query = new OperationQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setVehicleId(vehicleId);
        return Result.success(operationReportService.getDeliveryEfficiency(query));
    }
}
