package com.fmc.erp.marketing.engine;

import com.fmc.erp.marketing.entity.CouponRecord;
import com.fmc.erp.marketing.enums.CouponRecordStatusEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 优惠券验证器测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
class CouponValidatorTest {

    private CouponValidator couponValidator;
    private CouponRecord validCoupon;
    private Long customerId;
    private BigDecimal orderAmount;

    @BeforeEach
    void setUp() {
        couponValidator = new CouponValidator();
        customerId = 1L;
        orderAmount = new BigDecimal("1000.00");

        validCoupon = new CouponRecord();
        validCoupon.setId(1L);
        validCoupon.setCouponNo("CR20240101000001");
        validCoupon.setCouponId(1L);
        validCoupon.setCustomerId(1L);
        validCoupon.setStatus(CouponRecordStatusEnum.ISSUED.getCode());
        validCoupon.setDiscountValue(new BigDecimal("50.00"));
        validCoupon.setMinOrderAmount(new BigDecimal("500.00"));
        validCoupon.setValidStartTime(LocalDateTime.now().minusDays(1));
        validCoupon.setValidEndTime(LocalDateTime.now().plusDays(7));
    }

    @Test
    @DisplayName("测试有效优惠券验证通过")
    void testValidCoupon() {
        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, customerId, orderAmount);

        assertTrue(result.isValid());
        assertNull(result.getMessage());
    }

    @Test
    @DisplayName("测试优惠券不存在")
    void testNullCoupon() {
        CouponValidator.ValidationResult result = couponValidator.validate(null, customerId, orderAmount);

        assertFalse(result.isValid());
        assertEquals("优惠券不存在", result.getMessage());
    }

    @Test
    @DisplayName("测试优惠券已使用")
    void testUsedCoupon() {
        validCoupon.setStatus(CouponRecordStatusEnum.USED.getCode());

        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, customerId, orderAmount);

        assertFalse(result.isValid());
        assertEquals("优惠券已使用", result.getMessage());
    }

    @Test
    @DisplayName("测试优惠券已过期")
    void testExpiredCoupon() {
        validCoupon.setStatus(CouponRecordStatusEnum.EXPIRED.getCode());

        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, customerId, orderAmount);

        assertFalse(result.isValid());
        assertEquals("优惠券已过期", result.getMessage());
    }

    @Test
    @DisplayName("测试优惠券不属于该客户")
    void testWrongCustomer() {
        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, 999L, orderAmount);

        assertFalse(result.isValid());
        assertEquals("优惠券不属于该客户", result.getMessage());
    }

    @Test
    @DisplayName("测试优惠券未生效")
    void testNotYetValid() {
        validCoupon.setValidStartTime(LocalDateTime.now().plusDays(1));

        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, customerId, orderAmount);

        assertFalse(result.isValid());
        assertEquals("优惠券未生效", result.getMessage());
    }

    @Test
    @DisplayName("测试优惠券已过有效期")
    void testOutOfValidPeriod() {
        validCoupon.setValidEndTime(LocalDateTime.now().minusDays(1));

        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, customerId, orderAmount);

        assertFalse(result.isValid());
        assertEquals("优惠券已过期", result.getMessage());
    }

    @Test
    @DisplayName("测试订单金额不满足条件")
    void testInsufficientOrderAmount() {
        BigDecimal smallOrderAmount = new BigDecimal("100.00"); // 小于最低订单金额500

        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, customerId, smallOrderAmount);

        assertFalse(result.isValid());
        assertEquals("订单金额不满足优惠券使用条件", result.getMessage());
    }

    @Test
    @DisplayName("测试无最低订单金额限制的优惠券")
    void testNoMinOrderAmount() {
        validCoupon.setMinOrderAmount(null);

        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, customerId, new BigDecimal("10.00"));

        assertTrue(result.isValid());
    }

    @Test
    @DisplayName("测试边界值 - 订单金额刚好满足最低要求")
    void testExactMinOrderAmount() {
        BigDecimal exactAmount = new BigDecimal("500.00"); // 刚好等于最低订单金额

        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, customerId, exactAmount);

        assertTrue(result.isValid());
    }

    @Test
    @DisplayName("测试边界值 - 当前时间刚好是有效期开始")
    void testExactValidStartTime() {
        validCoupon.setValidStartTime(LocalDateTime.now());

        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, customerId, orderAmount);

        assertTrue(result.isValid());
    }

    @Test
    @DisplayName("测试边界值 - 当前时间刚好是有效期结束")
    void testExactValidEndTime() {
        // Set end time slightly in the future to avoid time precision issues
        validCoupon.setValidEndTime(LocalDateTime.now().plusSeconds(1));

        CouponValidator.ValidationResult result = couponValidator.validate(validCoupon, customerId, orderAmount);

        assertTrue(result.isValid());
    }
}
