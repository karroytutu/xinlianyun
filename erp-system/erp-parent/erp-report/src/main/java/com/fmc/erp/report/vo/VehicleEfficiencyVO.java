package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 车辆效率VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VehicleEfficiencyVO {

    /**
     * 统计周期
     */
    private PeriodVO period;

    /**
     * 汇总数据
     */
    private EfficiencySummaryVO summary;

    /**
     * 效率排行
     */
    private List<EfficiencyRankingVO> efficiencyRanking;

    @Data
    public static class PeriodVO {
        private String startDate;
        private String endDate;
    }

    @Data
    public static class EfficiencySummaryVO {
        private BigDecimal avgDeliveriesPerTrip;
        private BigDecimal avgTimePerDelivery;
        private BigDecimal avgDistancePerTrip;
        private BigDecimal fuelEfficiency;
    }

    @Data
    public static class EfficiencyRankingVO {
        private Integer rank;
        private Long vehicleId;
        private String vehicleNo;
        private BigDecimal efficiency;
        private BigDecimal deliveriesPerTrip;
        private BigDecimal avgTime;
        private BigDecimal onTimeRate;
    }
}
