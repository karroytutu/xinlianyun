package com.fmc.erp.marketing.engine;

import com.fmc.erp.marketing.dto.PriceCalculateDTO;
import com.fmc.erp.marketing.entity.CouponRecord;
import com.fmc.erp.marketing.entity.Promotion;
import com.fmc.erp.marketing.enums.CouponRecordStatusEnum;
import com.fmc.erp.marketing.enums.PromotionTypeEnum;
import com.fmc.erp.marketing.vo.PriceCalculateResultVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 价格计算引擎测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class PricingEngineTest {

    @Mock
    private PromotionRuleEvaluator promotionRuleEvaluator;

    @Mock
    private CouponValidator couponValidator;

    @InjectMocks
    private PricingEngine pricingEngine;

    private PriceCalculateDTO createRequest;
    private List<Promotion> promotions;

    @BeforeEach
    void setUp() {
        createRequest = new PriceCalculateDTO();
        createRequest.setCustomerId(1L);
        createRequest.setWarehouseId(1L);
        createRequest.setTotalAmount(new BigDecimal("1000.00"));
        createRequest.setMemberDiscount(null);
        createRequest.setCouponNo(null);

        List<PriceCalculateDTO.OrderItemDTO> items = new ArrayList<>();
        PriceCalculateDTO.OrderItemDTO item = new PriceCalculateDTO.OrderItemDTO();
        item.setProductId(1L);
        item.setProductCode("P001");
        item.setProductName("测试商品");
        item.setQuantity(10);
        item.setOriginalPrice(new BigDecimal("100.00"));
        item.setAmount(new BigDecimal("1000.00"));
        items.add(item);
        createRequest.setItems(items);

        promotions = new ArrayList<>();
    }

    @Test
    @DisplayName("测试无促销无优惠券的价格计算")
    void testCalculateWithoutPromotionAndCoupon() {
        PriceCalculateResultVO result = pricingEngine.calculate(createRequest, promotions, null);

        assertNotNull(result);
        assertEquals(0, result.getOriginalAmount().compareTo(new BigDecimal("1000.00")));
        assertEquals(0, result.getFinalAmount().compareTo(new BigDecimal("1000.00")));
        assertEquals(0, result.getTotalReduction().compareTo(BigDecimal.ZERO));
        assertEquals(0, result.getSpecialPriceReduction().compareTo(BigDecimal.ZERO));
        assertEquals(0, result.getFullReduction().compareTo(BigDecimal.ZERO));
        assertEquals(0, result.getCouponReduction().compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("测试特价促销的价格计算")
    void testCalculateWithSpecialPricePromotion() {
        // 创建特价促销
        Promotion specialPricePromotion = new Promotion();
        specialPricePromotion.setId(1L);
        specialPricePromotion.setPromotionNo("PROM001");
        specialPricePromotion.setPromotionName("特价促销");
        specialPricePromotion.setPromotionType(PromotionTypeEnum.SPECIAL_PRICE.getCode());
        specialPricePromotion.setPriority(1);
        promotions.add(specialPricePromotion);

        // Mock促销规则评估器
        when(promotionRuleEvaluator.isApplicable(any(), any())).thenReturn(true);
        Map<Long, BigDecimal> specialPrices = new HashMap<>();
        specialPrices.put(1L, new BigDecimal("80.00"));
        when(promotionRuleEvaluator.extractSpecialPrices(any())).thenReturn(specialPrices);

        PriceCalculateResultVO result = pricingEngine.calculate(createRequest, promotions, null);

        assertNotNull(result);
        assertEquals(0, result.getOriginalAmount().compareTo(new BigDecimal("1000.00")));
        // Special price: original 100 -> special 80 = 20 reduction (per item, not multiplied by quantity)
        assertEquals(0, result.getSpecialPriceReduction().compareTo(new BigDecimal("20.00")));
        assertEquals(0, result.getFinalAmount().compareTo(new BigDecimal("980.00")));
    }

    @Test
    @DisplayName("测试满减促销的价格计算")
    void testCalculateWithFullReductionPromotion() {
        // 创建满减促销
        Promotion fullReductionPromotion = new Promotion();
        fullReductionPromotion.setId(1L);
        fullReductionPromotion.setPromotionNo("PROM002");
        fullReductionPromotion.setPromotionName("满减促销");
        fullReductionPromotion.setPromotionType(PromotionTypeEnum.FULL_REDUCTION.getCode());
        fullReductionPromotion.setPriority(1);
        promotions.add(fullReductionPromotion);

        // Mock促销规则评估器
        when(promotionRuleEvaluator.calculateFullReduction(any(), any())).thenReturn(new BigDecimal("100.00"));

        PriceCalculateResultVO result = pricingEngine.calculate(createRequest, promotions, null);

        assertNotNull(result);
        assertEquals(0, result.getOriginalAmount().compareTo(new BigDecimal("1000.00")));
        assertEquals(0, result.getFullReduction().compareTo(new BigDecimal("100.00")));
        assertEquals(0, result.getFinalAmount().compareTo(new BigDecimal("900.00")));
    }

    @Test
    @DisplayName("测试会员折扣的价格计算")
    void testCalculateWithMemberDiscount() {
        createRequest.setMemberDiscount(new BigDecimal("0.95")); // 95折

        PriceCalculateResultVO result = pricingEngine.calculate(createRequest, promotions, null);

        assertNotNull(result);
        assertEquals(0, result.getOriginalAmount().compareTo(new BigDecimal("1000.00")));
        // Member discount: 100 * 0.05 = 5 (based on per-item original price)
        assertEquals(0, result.getMemberDiscountAmount().compareTo(new BigDecimal("5.00")));
        assertEquals(0, result.getFinalAmount().compareTo(new BigDecimal("995.00")));
    }

    @Test
    @DisplayName("测试优惠券的价格计算 - 满减券")
    void testCalculateWithFullReductionCoupon() {
        // 创建满减券记录
        CouponRecord couponRecord = new CouponRecord();
        couponRecord.setId(1L);
        couponRecord.setCouponNo("CR20240101000001");
        couponRecord.setCouponId(1L);
        couponRecord.setCustomerId(1L);
        couponRecord.setStatus(CouponRecordStatusEnum.ISSUED.getCode());
        couponRecord.setDiscountValue(new BigDecimal("50.00"));
        couponRecord.setMinOrderAmount(new BigDecimal("500.00"));
        couponRecord.setValidStartTime(LocalDateTime.now().minusDays(1));
        couponRecord.setValidEndTime(LocalDateTime.now().plusDays(7));

        PriceCalculateResultVO result = pricingEngine.calculate(createRequest, promotions, couponRecord);

        assertNotNull(result);
        assertEquals(0, result.getOriginalAmount().compareTo(new BigDecimal("1000.00")));
        assertEquals(0, result.getCouponReduction().compareTo(new BigDecimal("50.00")));
        assertEquals(0, result.getFinalAmount().compareTo(new BigDecimal("950.00")));
    }

    @Test
    @DisplayName("测试优惠券的价格计算 - 折扣券")
    void testCalculateWithDiscountCoupon() {
        // 创建折扣券记录（9折）
        CouponRecord couponRecord = new CouponRecord();
        couponRecord.setId(1L);
        couponRecord.setCouponNo("CR20240101000001");
        couponRecord.setCouponId(1L);
        couponRecord.setCustomerId(1L);
        couponRecord.setStatus(CouponRecordStatusEnum.ISSUED.getCode());
        couponRecord.setDiscountValue(new BigDecimal("0.90")); // 9折
        couponRecord.setMinOrderAmount(new BigDecimal("500.00"));
        couponRecord.setMaxDiscountAmount(new BigDecimal("100.00"));
        couponRecord.setValidStartTime(LocalDateTime.now().minusDays(1));
        couponRecord.setValidEndTime(LocalDateTime.now().plusDays(7));

        PriceCalculateResultVO result = pricingEngine.calculate(createRequest, promotions, couponRecord);

        assertNotNull(result);
        assertEquals(0, result.getOriginalAmount().compareTo(new BigDecimal("1000.00")));
        // 1000 * (1 - 0.9) = 100, but limited to max discount amount
        assertEquals(0, result.getCouponReduction().compareTo(new BigDecimal("100.00")));
        assertEquals(0, result.getFinalAmount().compareTo(new BigDecimal("900.00")));
    }

    @Test
    @DisplayName("测试价格计算优先级：特价 > 会员折扣 > 满减 > 优惠券")
    void testCalculatePriority() {
        // 设置会员折扣
        createRequest.setMemberDiscount(new BigDecimal("0.95")); // 95折

        // 创建满减促销
        Promotion fullReductionPromotion = new Promotion();
        fullReductionPromotion.setId(1L);
        fullReductionPromotion.setPromotionNo("PROM002");
        fullReductionPromotion.setPromotionName("满减促销");
        fullReductionPromotion.setPromotionType(PromotionTypeEnum.FULL_REDUCTION.getCode());
        fullReductionPromotion.setPriority(1);
        promotions.add(fullReductionPromotion);

        // Mock促销规则评估器
        when(promotionRuleEvaluator.calculateFullReduction(any(), any())).thenReturn(new BigDecimal("50.00"));

        // 创建满减券
        CouponRecord couponRecord = new CouponRecord();
        couponRecord.setId(1L);
        couponRecord.setCouponNo("CR20240101000001");
        couponRecord.setCouponId(1L);
        couponRecord.setCustomerId(1L);
        couponRecord.setStatus(CouponRecordStatusEnum.ISSUED.getCode());
        couponRecord.setDiscountValue(new BigDecimal("30.00"));
        couponRecord.setMinOrderAmount(new BigDecimal("500.00"));
        couponRecord.setValidStartTime(LocalDateTime.now().minusDays(1));
        couponRecord.setValidEndTime(LocalDateTime.now().plusDays(7));

        PriceCalculateResultVO result = pricingEngine.calculate(createRequest, promotions, couponRecord);

        assertNotNull(result);
        assertEquals(0, result.getOriginalAmount().compareTo(new BigDecimal("1000.00")));
        // Member discount: 100 * 0.05 = 5 (based on per-item original price)
        assertEquals(0, result.getMemberDiscountAmount().compareTo(new BigDecimal("5.00")));
        // Full reduction: 50
        assertEquals(0, result.getFullReduction().compareTo(new BigDecimal("50.00")));
        // Coupon: 30
        assertEquals(0, result.getCouponReduction().compareTo(new BigDecimal("30.00")));
        // Total reduction: 5 + 50 + 30 = 85
        assertEquals(0, result.getTotalReduction().compareTo(new BigDecimal("85.00")));
        // Final amount: 1000 - 85 = 915
        assertEquals(0, result.getFinalAmount().compareTo(new BigDecimal("915.00")));
    }

    @Test
    @DisplayName("测试最终金额不为负")
    void testFinalAmountNotNegative() {
        // 创建一个优惠金额超过订单金额的优惠券
        CouponRecord couponRecord = new CouponRecord();
        couponRecord.setId(1L);
        couponRecord.setCouponNo("CR20240101000001");
        couponRecord.setCouponId(1L);
        couponRecord.setCustomerId(1L);
        couponRecord.setStatus(CouponRecordStatusEnum.ISSUED.getCode());
        couponRecord.setDiscountValue(new BigDecimal("2000.00")); // 超过订单金额
        couponRecord.setMinOrderAmount(BigDecimal.ZERO);
        couponRecord.setValidStartTime(LocalDateTime.now().minusDays(1));
        couponRecord.setValidEndTime(LocalDateTime.now().plusDays(7));

        PriceCalculateResultVO result = pricingEngine.calculate(createRequest, promotions, couponRecord);

        assertNotNull(result);
        assertEquals(0, result.getOriginalAmount().compareTo(new BigDecimal("1000.00")));
        assertEquals(0, result.getFinalAmount().compareTo(BigDecimal.ZERO)); // Final amount cannot be negative
    }
}
