package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 配送效率VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class DeliveryEfficiencyVO {

    /**
     * 统计周期
     */
    private PeriodVO period;

    /**
     * 汇总数据
     */
    private EfficiencySummaryVO summary;

    /**
     * 按时段数据
     */
    private List<TimeSlotDataVO> byTimeSlot;

    /**
     * 按司机数据
     */
    private List<DriverDataVO> byDriver;

    @Data
    public static class PeriodVO {
        private String startDate;
        private String endDate;
    }

    @Data
    public static class EfficiencySummaryVO {
        private Integer totalDeliveries;
        private Integer onTimeDeliveries;
        private BigDecimal onTimeRate;
        private BigDecimal avgDeliveryTime;
        private BigDecimal avgDistance;
    }

    @Data
    public static class TimeSlotDataVO {
        private String timeSlot;
        private Integer count;
        private BigDecimal avgTime;
        private BigDecimal onTimeRate;
    }

    @Data
    public static class DriverDataVO {
        private Long driverId;
        private String driverName;
        private Integer deliveryCount;
        private BigDecimal avgTime;
        private BigDecimal onTimeRate;
        private BigDecimal totalDistance;
    }
}
