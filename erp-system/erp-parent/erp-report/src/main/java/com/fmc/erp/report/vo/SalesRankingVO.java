package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售排行VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SalesRankingVO {

    /**
     * 统计周期
     */
    private PeriodVO period;

    /**
     * 排行数据
     */
    private List<RankingItemVO> ranking;

    @Data
    public static class PeriodVO {
        private String startDate;
        private String endDate;
    }

    @Data
    public static class RankingItemVO {
        private Integer rank;
        private Long customerId;
        private String customerName;
        private Long productId;
        private String productCode;
        private String productName;
        private String categoryName;
        private Integer orderCount;
        private BigDecimal totalQuantity;
        private BigDecimal totalAmount;
        private BigDecimal avgOrderAmount;
        private BigDecimal avgPrice;
        private BigDecimal growthRate;
    }
}
