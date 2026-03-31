package com.fmc.erp.marketing.engine;

import com.fmc.erp.marketing.dto.PriceCalculateDTO;
import com.fmc.erp.marketing.entity.CouponRecord;
import com.fmc.erp.marketing.entity.Promotion;
import com.fmc.erp.marketing.enums.CouponTypeEnum;
import com.fmc.erp.marketing.enums.PromotionTypeEnum;
import com.fmc.erp.marketing.vo.PriceCalculateResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 价格计算引擎
 * <p>
 * 负责计算订单的促销价格，按照优先级依次应用：
 * 1. 特价促销 (SPECIAL_PRICE)
 * 2. 会员折扣
 * 3. 满减促销 (FULL_REDUCTION)
 * 4. 优惠券
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PricingEngine {

    private final PromotionRuleEvaluator promotionRuleEvaluator;
    private final CouponValidator couponValidator;

    /**
     * 计算订单价格
     *
     * @param request         价格计算请求
     * @param promotions      生效的促销方案列表
     * @param couponRecord    优惠券记录（可选）
     * @return 价格计算结果
     */
    public PriceCalculateResultVO calculate(PriceCalculateDTO request,
                                            List<Promotion> promotions,
                                            CouponRecord couponRecord) {
        log.info("开始计算订单价格，customerId: {}, totalAmount: {}", 
                request.getCustomerId(), request.getTotalAmount());

        PriceCalculateResultVO result = new PriceCalculateResultVO();
        result.setOriginalAmount(request.getTotalAmount());
        result.setAppliedPromotions(new ArrayList<>());
        result.setPriceDetails(new ArrayList<>());

        // 初始化商品明细
        List<PriceCalculateResultVO.PriceDetailVO> priceDetails = initPriceDetails(request);
        result.setPriceDetails(priceDetails);

        BigDecimal currentAmount = request.getTotalAmount();

        // 步骤1：应用特价促销
        BigDecimal specialPriceReduction = applySpecialPricePromotions(
                priceDetails, promotions, request);
        result.setSpecialPriceReduction(specialPriceReduction);
        currentAmount = currentAmount.subtract(specialPriceReduction);
        log.debug("特价促销减免: {}, 当前金额: {}", specialPriceReduction, currentAmount);

        // 步骤2：应用会员折扣
        BigDecimal memberDiscountAmount = applyMemberDiscount(
                priceDetails, request.getMemberDiscount());
        result.setMemberDiscountAmount(memberDiscountAmount);
        currentAmount = currentAmount.subtract(memberDiscountAmount);
        log.debug("会员折扣减免: {}, 当前金额: {}", memberDiscountAmount, currentAmount);

        // 步骤3：应用满减促销
        BigDecimal fullReduction = applyFullReductionPromotions(
                currentAmount, promotions, result.getAppliedPromotions());
        result.setFullReduction(fullReduction);
        currentAmount = currentAmount.subtract(fullReduction);
        log.debug("满减促销减免: {}, 当前金额: {}", fullReduction, currentAmount);

        // 步骤4：应用优惠券
        BigDecimal couponReduction = BigDecimal.ZERO;
        if (couponRecord != null) {
            couponReduction = applyCoupon(currentAmount, couponRecord, result);
            result.setCouponReduction(couponReduction);
            currentAmount = currentAmount.subtract(couponReduction);
            log.debug("优惠券减免: {}, 当前金额: {}", couponReduction, currentAmount);
        } else {
            result.setCouponReduction(BigDecimal.ZERO);
            result.setAppliedCoupon(null);
        }

        // 计算总减免和最终金额
        BigDecimal totalReduction = specialPriceReduction
                .add(memberDiscountAmount)
                .add(fullReduction)
                .add(couponReduction);
        result.setTotalReduction(totalReduction);

        // 确保最终金额不为负
        BigDecimal finalAmount = currentAmount.compareTo(BigDecimal.ZERO) < 0 
                ? BigDecimal.ZERO : currentAmount;
        result.setFinalAmount(finalAmount.setScale(2, RoundingMode.HALF_UP));

        log.info("价格计算完成，原价: {}, 最终价: {}", 
                result.getOriginalAmount(), result.getFinalAmount());

        return result;
    }

    /**
     * 初始化商品明细
     */
    private List<PriceCalculateResultVO.PriceDetailVO> initPriceDetails(PriceCalculateDTO request) {
        return request.getItems().stream().map(item -> {
            PriceCalculateResultVO.PriceDetailVO detail = new PriceCalculateResultVO.PriceDetailVO();
            detail.setProductId(item.getProductId());
            detail.setProductName(item.getProductName());
            detail.setOriginalPrice(item.getOriginalPrice());
            detail.setFinalPrice(item.getOriginalPrice());
            detail.setPromotions(new ArrayList<>());
            return detail;
        }).collect(Collectors.toList());
    }

    /**
     * 应用特价促销
     */
    private BigDecimal applySpecialPricePromotions(List<PriceCalculateResultVO.PriceDetailVO> priceDetails,
                                                   List<Promotion> promotions,
                                                   PriceCalculateDTO request) {
        BigDecimal totalReduction = BigDecimal.ZERO;

        // 筛选特价促销并按优先级排序
        List<Promotion> specialPricePromotions = promotions.stream()
                .filter(p -> PromotionTypeEnum.SPECIAL_PRICE.getCode().equals(p.getPromotionType()))
                .filter(p -> promotionRuleEvaluator.isApplicable(p, request))
                .sorted(Comparator.comparing(Promotion::getPriority))
                .collect(Collectors.toList());

        // 构建商品ID到明细的映射
        Map<Long, PriceCalculateResultVO.PriceDetailVO> detailMap = priceDetails.stream()
                .collect(Collectors.toMap(PriceCalculateResultVO.PriceDetailVO::getProductId, d -> d));

        for (Promotion promotion : specialPricePromotions) {
            Map<Long, BigDecimal> specialPrices = promotionRuleEvaluator.extractSpecialPrices(promotion);
            
            for (Map.Entry<Long, BigDecimal> entry : specialPrices.entrySet()) {
                PriceCalculateResultVO.PriceDetailVO detail = detailMap.get(entry.getKey());
                if (detail != null) {
                    BigDecimal originalPrice = detail.getOriginalPrice();
                    BigDecimal specialPrice = entry.getValue();
                    
                    if (specialPrice.compareTo(originalPrice) < 0) {
                        BigDecimal reduction = originalPrice.subtract(specialPrice);
                        detail.setFinalPrice(specialPrice);
                        
                        // 记录应用的促销
                        PriceCalculateResultVO.AppliedPromotionVO applied = new PriceCalculateResultVO.AppliedPromotionVO();
                        applied.setPromotionId(promotion.getId());
                        applied.setPromotionNo(promotion.getPromotionNo());
                        applied.setPromotionName(promotion.getPromotionName());
                        applied.setPromotionType(promotion.getPromotionType());
                        applied.setReductionAmount(reduction);
                        applied.setDescription("特价: " + specialPrice);
                        detail.getPromotions().add(applied);
                        
                        totalReduction = totalReduction.add(reduction);
                    }
                }
            }
        }

        return totalReduction.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 应用会员折扣
     */
    private BigDecimal applyMemberDiscount(List<PriceCalculateResultVO.PriceDetailVO> priceDetails,
                                          BigDecimal memberDiscount) {
        if (memberDiscount == null || memberDiscount.compareTo(BigDecimal.ZERO) <= 0 
                || memberDiscount.compareTo(BigDecimal.ONE) >= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalReduction = BigDecimal.ZERO;
        BigDecimal discountRate = BigDecimal.ONE.subtract(memberDiscount);

        for (PriceCalculateResultVO.PriceDetailVO detail : priceDetails) {
            BigDecimal originalPrice = detail.getOriginalPrice();
            BigDecimal reduction = originalPrice.multiply(discountRate);
            BigDecimal finalPrice = originalPrice.subtract(reduction);
            
            detail.setFinalPrice(finalPrice.setScale(2, RoundingMode.HALF_UP));
            totalReduction = totalReduction.add(reduction);
        }

        return totalReduction.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 应用满减促销
     */
    private BigDecimal applyFullReductionPromotions(BigDecimal currentAmount,
                                                    List<Promotion> promotions,
                                                    List<PriceCalculateResultVO.AppliedPromotionVO> appliedPromotions) {
        BigDecimal totalReduction = BigDecimal.ZERO;

        // 筛选满减促销并按优先级排序
        List<Promotion> fullReductionPromotions = promotions.stream()
                .filter(p -> PromotionTypeEnum.FULL_REDUCTION.getCode().equals(p.getPromotionType()))
                .sorted(Comparator.comparing(Promotion::getPriority))
                .collect(Collectors.toList());

        for (Promotion promotion : fullReductionPromotions) {
            BigDecimal reduction = promotionRuleEvaluator.calculateFullReduction(promotion, currentAmount);
            
            if (reduction.compareTo(BigDecimal.ZERO) > 0) {
                totalReduction = totalReduction.add(reduction);
                currentAmount = currentAmount.subtract(reduction);

                // 记录应用的促销
                PriceCalculateResultVO.AppliedPromotionVO applied = new PriceCalculateResultVO.AppliedPromotionVO();
                applied.setPromotionId(promotion.getId());
                applied.setPromotionNo(promotion.getPromotionNo());
                applied.setPromotionName(promotion.getPromotionName());
                applied.setPromotionType(promotion.getPromotionType());
                applied.setReductionAmount(reduction);
                applied.setDescription("满减: -" + reduction);
                appliedPromotions.add(applied);
            }
        }

        return totalReduction.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 应用优惠券
     */
    private BigDecimal applyCoupon(BigDecimal currentAmount,
                                   CouponRecord couponRecord,
                                   PriceCalculateResultVO result) {
        BigDecimal discountAmount = calculateCouponDiscount(couponRecord, currentAmount);
        
        if (discountAmount.compareTo(BigDecimal.ZERO) > 0) {
            PriceCalculateResultVO.AppliedCouponVO appliedCoupon = new PriceCalculateResultVO.AppliedCouponVO();
            appliedCoupon.setCouponNo(couponRecord.getCouponNo());
            appliedCoupon.setCouponName("优惠券");
            appliedCoupon.setCouponType(couponRecord.getCouponNo().startsWith("CR") ? "DISCOUNT" : "FULL_REDUCTION");
            appliedCoupon.setDiscountAmount(discountAmount);
            result.setAppliedCoupon(appliedCoupon);
        }

        return discountAmount.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 计算优惠券折扣金额
     */
    private BigDecimal calculateCouponDiscount(CouponRecord couponRecord, BigDecimal orderAmount) {
        String couponType = inferCouponType(couponRecord);
        
        switch (couponType) {
            case "FULL_REDUCTION":
            case "CASH":
                return couponRecord.getDiscountValue();
            case "DISCOUNT":
                BigDecimal discountRate = BigDecimal.ONE.subtract(couponRecord.getDiscountValue());
                BigDecimal discountAmount = orderAmount.multiply(discountRate);
                
                // 检查最大优惠金额限制
                if (couponRecord.getMaxDiscountAmount() != null 
                        && discountAmount.compareTo(couponRecord.getMaxDiscountAmount()) > 0) {
                    discountAmount = couponRecord.getMaxDiscountAmount();
                }
                return discountAmount;
            default:
                return BigDecimal.ZERO;
        }
    }

    /**
     * 推断优惠券类型
     */
    private String inferCouponType(CouponRecord couponRecord) {
        BigDecimal discountValue = couponRecord.getDiscountValue();
        
        // 如果优惠值小于1，认为是折扣券
        if (discountValue.compareTo(BigDecimal.ONE) < 0) {
            return "DISCOUNT";
        }
        
        // 如果有最低订单金额要求，认为是满减券
        if (couponRecord.getMinOrderAmount() != null 
                && couponRecord.getMinOrderAmount().compareTo(BigDecimal.ZERO) > 0) {
            return "FULL_REDUCTION";
        }
        
        return "CASH";
    }
}
