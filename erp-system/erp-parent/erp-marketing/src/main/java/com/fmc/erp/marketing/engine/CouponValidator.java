package com.fmc.erp.marketing.engine;

import com.fmc.erp.marketing.entity.CouponRecord;
import com.fmc.erp.marketing.enums.CouponRecordStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券验证器
 * <p>
 * 负责验证优惠券的有效性
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class CouponValidator {

    /**
     * 验证优惠券是否可用
     *
     * @param couponRecord 优惠券记录
     * @param customerId   客户ID
     * @param orderAmount  订单金额
     * @return 验证结果
     */
    public ValidationResult validate(CouponRecord couponRecord, Long customerId, BigDecimal orderAmount) {
        if (couponRecord == null) {
            return ValidationResult.fail("优惠券不存在");
        }

        // 验证状态
        if (!CouponRecordStatusEnum.ISSUED.getCode().equals(couponRecord.getStatus())) {
            if (CouponRecordStatusEnum.USED.getCode().equals(couponRecord.getStatus())) {
                return ValidationResult.fail("优惠券已使用");
            } else if (CouponRecordStatusEnum.EXPIRED.getCode().equals(couponRecord.getStatus())) {
                return ValidationResult.fail("优惠券已过期");
            }
            return ValidationResult.fail("优惠券状态无效");
        }

        // 验证归属
        if (!couponRecord.getCustomerId().equals(customerId)) {
            return ValidationResult.fail("优惠券不属于该客户");
        }

        // 验证有效期
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(couponRecord.getValidStartTime())) {
            return ValidationResult.fail("优惠券未生效");
        }
        if (now.isAfter(couponRecord.getValidEndTime())) {
            return ValidationResult.fail("优惠券已过期");
        }

        // 验证订单金额门槛
        if (couponRecord.getMinOrderAmount() != null 
                && orderAmount.compareTo(couponRecord.getMinOrderAmount()) < 0) {
            return ValidationResult.fail("订单金额不满足优惠券使用条件");
        }

        return ValidationResult.success();
    }

    /**
     * 验证结果
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        private ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public static ValidationResult success() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult fail(String message) {
            return new ValidationResult(false, message);
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }
    }
}
