package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存周转VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InventoryTurnoverVO {

    /**
     * 统计周期
     */
    private PeriodVO period;

    /**
     * 汇总数据
     */
    private TurnoverSummaryVO summary;

    /**
     * 周转记录
     */
    private List<TurnoverItemVO> records;

    @Data
    public static class PeriodVO {
        private String startDate;
        private String endDate;
    }

    @Data
    public static class TurnoverSummaryVO {
        private BigDecimal avgTurnoverRate;
        private BigDecimal avgTurnoverDays;
        private Integer slowMovingCount;
        private Integer deadStockCount;
    }

    @Data
    public static class TurnoverItemVO {
        private Long skuId;
        private String skuCode;
        private String productName;
        private String categoryName;
        private BigDecimal avgInventory;
        private BigDecimal salesQuantity;
        private BigDecimal turnoverRate;
        private BigDecimal turnoverDays;
        private String status;
    }
}
