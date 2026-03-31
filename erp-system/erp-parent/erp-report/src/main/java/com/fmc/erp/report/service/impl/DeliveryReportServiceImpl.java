package com.fmc.erp.report.service.impl;

import com.fmc.erp.report.dto.DeliveryQueryDTO;
import com.fmc.erp.report.service.IDeliveryReportService;
import com.fmc.erp.report.vo.VehicleDeliveryVO;
import com.fmc.erp.report.vo.VehicleEfficiencyVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * 配送报表服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryReportServiceImpl implements IDeliveryReportService {

    @Override
    public VehicleDeliveryVO getStatistics(DeliveryQueryDTO query) {
        VehicleDeliveryVO vo = new VehicleDeliveryVO();

        // 汇总数据
        VehicleDeliveryVO.VehicleSummaryVO summary = new VehicleDeliveryVO.VehicleSummaryVO();
        summary.setTotalVehicles(0);
        summary.setActiveVehicles(0);
        summary.setTotalTrips(0);
        summary.setTotalDistance(BigDecimal.ZERO);
        summary.setTotalDeliveries(0);
        vo.setSummary(summary);

        vo.setByVehicle(new ArrayList<>());

        return vo;
    }

    @Override
    public VehicleEfficiencyVO getEfficiency(DeliveryQueryDTO query) {
        VehicleEfficiencyVO vo = new VehicleEfficiencyVO();

        VehicleEfficiencyVO.PeriodVO period = new VehicleEfficiencyVO.PeriodVO();
        period.setStartDate(query.getStartDate());
        period.setEndDate(query.getEndDate());
        vo.setPeriod(period);

        // 汇总数据
        VehicleEfficiencyVO.EfficiencySummaryVO summary = new VehicleEfficiencyVO.EfficiencySummaryVO();
        summary.setAvgDeliveriesPerTrip(BigDecimal.ZERO);
        summary.setAvgTimePerDelivery(BigDecimal.ZERO);
        summary.setAvgDistancePerTrip(BigDecimal.ZERO);
        summary.setFuelEfficiency(BigDecimal.ZERO);
        vo.setSummary(summary);

        vo.setEfficiencyRanking(new ArrayList<>());

        return vo;
    }
}
