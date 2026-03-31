package com.fmc.erp.report.dto.client;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 客户统计数据DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CustomerStatisticsDTO {

    /**
     * 客户总数
     */
    private Integer totalCustomers;

    /**
     * 活跃客户数
     */
    private Integer activeCustomers;

    /**
     * 新增客户数
     */
    private Integer newCustomers;

    /**
     * 流失客户数
     */
    private Integer lostCustomers;

    /**
     * 按等级数据
     */
    private List<ByLevelDTO> byLevel;

    /**
     * 客户记录
     */
    private List<CustomerRecordDTO> records;

    @Data
    public static class ByLevelDTO {
        private String level;
        private Integer count;
        private BigDecimal totalAmount;
        private BigDecimal percentage;
    }

    @Data
    public static class CustomerRecordDTO {
        private Long customerId;
        private String customerName;
        private String level;
        private Integer orderCount;
        private BigDecimal totalAmount;
        private BigDecimal avgOrderAmount;
        private String lastOrderDate;
        private Integer activeDays;
        private String favoriteCategory;
        private BigDecimal growthRate;
    }
}
