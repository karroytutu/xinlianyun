package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 客户信用VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CustomerCreditVO {

    /**
     * 汇总数据
     */
    private CreditSummaryVO summary;

    /**
     * 信用记录
     */
    private List<CreditRecordVO> records;

    @Data
    public static class CreditSummaryVO {
        private BigDecimal totalCreditLimit;
        private BigDecimal totalUsedCredit;
        private BigDecimal totalAvailableCredit;
        private BigDecimal utilizationRate;
        private Integer warningCount;
    }

    @Data
    public static class CreditRecordVO {
        private Long customerId;
        private String customerName;
        private BigDecimal creditLimit;
        private BigDecimal usedCredit;
        private BigDecimal availableCredit;
        private BigDecimal utilizationRate;
        private BigDecimal overdueAmount;
        private String status;
    }
}
