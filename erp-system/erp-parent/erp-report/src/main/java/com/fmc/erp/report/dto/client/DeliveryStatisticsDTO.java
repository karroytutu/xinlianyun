package com.fmc.erp.report.dto.client;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 配送统计数据DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class DeliveryStatisticsDTO {

    /**
     * 总配送次数
     */
    private Integer totalDeliveries;

    /**
     * 准时配送次数
     */
    private Integer onTimeDeliveries;

    /**
     * 准时率
     */
    private BigDecimal onTimeRate;

    /**
     * 平均配送时长（小时）
     */
    private BigDecimal avgDeliveryTime;

    /**
     * 平均配送距离
     */
    private BigDecimal avgDistance;

    /**
     * 待配送订单数
     */
    private Integer pendingOrders;

    /**
     * 配送中订单数
     */
    private Integer inTransitOrders;

    /**
     * 今日已配送数
     */
    private Integer todayDelivered;

    /**
     * 按时段数据
     */
    private List<TimeSlotDataDTO> byTimeSlot;

    /**
     * 按司机数据
     */
    private List<DriverDataDTO> byDriver;

    /**
     * 按车辆数据
     */
    private List<VehicleDataDTO> byVehicle;

    @Data
    public static class TimeSlotDataDTO {
        private String timeSlot;
        private Integer count;
        private BigDecimal avgTime;
        private BigDecimal onTimeRate;
    }

    @Data
    public static class DriverDataDTO {
        private Long driverId;
        private String driverName;
        private Integer deliveryCount;
        private BigDecimal avgTime;
        private BigDecimal onTimeRate;
        private BigDecimal totalDistance;
    }

    @Data
    public static class VehicleDataDTO {
        private Long vehicleId;
        private String vehicleNo;
        private String driverName;
        private Integer tripCount;
        private Integer deliveryCount;
        private BigDecimal totalDistance;
        private BigDecimal totalWeight;
        private BigDecimal avgDeliveryTime;
        private BigDecimal fuelConsumption;
    }
}
