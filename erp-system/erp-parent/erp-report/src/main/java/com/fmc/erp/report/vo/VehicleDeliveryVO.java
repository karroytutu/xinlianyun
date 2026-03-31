package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 车辆配送VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VehicleDeliveryVO {

    /**
     * 汇总数据
     */
    private VehicleSummaryVO summary;

    /**
     * 按车辆数据
     */
    private List<VehicleItemVO> byVehicle;

    @Data
    public static class VehicleSummaryVO {
        private Integer totalVehicles;
        private Integer activeVehicles;
        private Integer totalTrips;
        private BigDecimal totalDistance;
        private Integer totalDeliveries;
    }

    @Data
    public static class VehicleItemVO {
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
