package com.fmc.erp.finance.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 核销金额计算工具
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Component
public class SettlementCalculator {

    /**
     * 计算核销后的剩余金额
     *
     * @param originalAmount 原始金额
     * @param settledAmount  已核销金额
     * @param currentAmount  本次核销金额
     * @return 核销后剩余金额
     */
    public BigDecimal calculateRemainingAmount(BigDecimal originalAmount, BigDecimal settledAmount, BigDecimal currentAmount) {
        return originalAmount.subtract(settledAmount).subtract(currentAmount);
    }

    /**
     * 校验核销金额是否合法
     *
     * @param remainingAmount 剩余金额
     * @param settleAmount    核销金额
     * @return true-合法，false-不合法
     */
    public boolean validateSettleAmount(BigDecimal remainingAmount, BigDecimal settleAmount) {
        if (settleAmount == null || settleAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return settleAmount.compareTo(remainingAmount) <= 0;
    }

    /**
     * 计算核销比例
     *
     * @param settleAmount   核销金额
     * @param totalAmount    总金额
     * @return 核销比例（0-1之间）
     */
    public BigDecimal calculateSettleRatio(BigDecimal settleAmount, BigDecimal totalAmount) {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return settleAmount.divide(totalAmount, 4, RoundingMode.HALF_UP);
    }

    /**
     * 判断是否已完全核销
     *
     * @param remainingAmount 剩余金额
     * @return true-已完全核销，false-未完全核销
     */
    public boolean isFullySettled(BigDecimal remainingAmount) {
        return remainingAmount.compareTo(BigDecimal.ZERO) <= 0;
    }

    /**
     * 计算优惠后的实收/付金额
     *
     * @param totalAmount    总金额
     * @param discountAmount 优惠金额
     * @return 实收/付金额
     */
    public BigDecimal calculateActualAmount(BigDecimal totalAmount, BigDecimal discountAmount) {
        if (discountAmount == null) {
            return totalAmount;
        }
        return totalAmount.subtract(discountAmount);
    }
}
