package com.fmc.erp.report.dto.client;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售统计数据DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SalesStatisticsDTO {

    /**
     * 订单数量
     */
    private Integer orderCount;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 总数量
     */
    private BigDecimal totalQuantity;

    /**
     * 客户数量
     */
    private Integer customerCount;

    /**
     * 平均订单金额
     */
    private BigDecimal avgOrderAmount;

    /**
     * 月销售额
     */
    private BigDecimal monthAmount;

    /**
     * 月增长率
     */
    private BigDecimal monthGrowth;

    /**
     * 目标完成率
     */
    private BigDecimal targetCompletion;

    /**
     * 按小时数据
     */
    private List<HourlyDataDTO> byHour;

    /**
     * 按客户数据
     */
    private List<CustomerDataDTO> byCustomer;

    /**
     * 热门商品
     */
    private List<ProductDataDTO> topProducts;

    @Data
    public static class HourlyDataDTO {
        private Integer hour;
        private Integer orderCount;
        private BigDecimal amount;
    }

    @Data
    public static class CustomerDataDTO {
        private Long customerId;
        private String customerName;
        private Integer orderCount;
        private BigDecimal amount;
    }

    @Data
    public static class ProductDataDTO {
        private Long productId;
        private String productName;
        private BigDecimal quantity;
        private BigDecimal amount;
    }
}
