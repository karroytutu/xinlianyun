package com.fmc.erp.report.controller;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.DeliveryQueryDTO;
import com.fmc.erp.report.service.IDeliveryReportService;
import com.fmc.erp.report.vo.VehicleDeliveryVO;
import com.fmc.erp.report.vo.VehicleEfficiencyVO;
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
 * 配送报表控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/report/v1/delivery")
@RequiredArgsConstructor
@Validated
public class DeliveryReportController {

    private final IDeliveryReportService deliveryReportService;

    /**
     * 配送统计
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param vehicleId 车辆ID
     * @return 配送统计
     */
    @GetMapping("/statistics")
    public Result<VehicleDeliveryVO> getStatistics(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "vehicleId", required = false) Long vehicleId) {
        log.info("配送统计查询: startDate={}, endDate={}, vehicleId={}",
                startDate, endDate, vehicleId);

        DeliveryQueryDTO query = new DeliveryQueryDTO();
        query.setStartDate(startDate.toString());
        query.setEndDate(endDate.toString());
        query.setVehicleId(vehicleId);

        VehicleDeliveryVO vo = deliveryReportService.getStatistics(query);
        return Result.success(vo);
    }

    /**
     * 配送效率
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param vehicleId 车辆ID
     * @return 配送效率
     */
    @GetMapping("/efficiency")
    public Result<VehicleEfficiencyVO> getEfficiency(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "vehicleId", required = false) Long vehicleId) {
        log.info("配送效率查询: startDate={}, endDate={}, vehicleId={}",
                startDate, endDate, vehicleId);

        DeliveryQueryDTO query = new DeliveryQueryDTO();
        query.setStartDate(startDate.toString());
        query.setEndDate(endDate.toString());
        query.setVehicleId(vehicleId);

        VehicleEfficiencyVO vo = deliveryReportService.getEfficiency(query);
        return Result.success(vo);
    }
}
