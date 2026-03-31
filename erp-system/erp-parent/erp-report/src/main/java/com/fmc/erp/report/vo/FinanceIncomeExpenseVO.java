package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 财务收支VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class FinanceIncomeExpenseVO {

    /**
     * 统计周期
     */
    private PeriodVO period;

    /**
     * 汇总数据
     */
    private IncomeExpenseSummaryVO summary;

    /**
     * 按类型收入
     */
    private List<TypeDataVO> byType;

    /**
     * 支出明细
     */
    private List<TypeDataVO> expenseBreakdown;

    /**
     * 趋势数据
     */
    private List<TrendItemVO> trend;

    @Data
    public static class PeriodVO {
        private String startDate;
        private String endDate;
    }

    @Data
    public static class IncomeExpenseSummaryVO {
        private BigDecimal totalIncome;
        private BigDecimal totalExpense;
        private BigDecimal netIncome;
        private BigDecimal profitMargin;
    }

    @Data
    public static class TypeDataVO {
        private String type;
        private String typeName;
        private BigDecimal amount;
        private BigDecimal percentage;
    }

    @Data
    public static class TrendItemVO {
        private String date;
        private BigDecimal income;
        private BigDecimal expense;
        private BigDecimal net;
    }
}
