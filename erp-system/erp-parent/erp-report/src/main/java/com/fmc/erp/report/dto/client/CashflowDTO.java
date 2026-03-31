package com.fmc.erp.report.dto.client;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 现金流数据DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CashflowDTO {

    /**
     * 期初余额
     */
    private BigDecimal openingBalance;

    /**
     * 期末余额
     */
    private BigDecimal closingBalance;

    /**
     * 净现金流
     */
    private BigDecimal netCashFlow;

    /**
     * 经营活动
     */
    private CashflowActivityDTO operatingActivities;

    /**
     * 投资活动
     */
    private CashflowActivityDTO investingActivities;

    /**
     * 筹资活动
     */
    private CashflowActivityDTO financingActivities;

    @Data
    public static class CashflowActivityDTO {
        private BigDecimal cashInflow;
        private BigDecimal cashOutflow;
        private BigDecimal netCashFlow;
        private List<CashflowDetailDTO> details;
    }

    @Data
    public static class CashflowDetailDTO {
        private String item;
        private BigDecimal amount;
    }
}
