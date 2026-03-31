package com.fmc.erp.marketing.service.impl;

import com.fmc.erp.marketing.dto.PriceCalculateDTO;
import com.fmc.erp.marketing.engine.CouponValidator;
import com.fmc.erp.marketing.engine.PricingEngine;
import com.fmc.erp.marketing.engine.PromotionRuleEvaluator;
import com.fmc.erp.marketing.entity.CouponRecord;
import com.fmc.erp.marketing.entity.Promotion;
import com.fmc.erp.marketing.enums.CouponRecordStatusEnum;
import com.fmc.erp.marketing.enums.PromotionStatusEnum;
import com.fmc.erp.marketing.mapper.CouponRecordMapper;
import com.fmc.erp.marketing.mapper.PromotionMapper;
import com.fmc.erp.marketing.service.IPricingService;
import com.fmc.erp.marketing.vo.PriceCalculateResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PricingServiceImpl implements IPricingService {

    private final PricingEngine pricingEngine;
    private final PromotionRuleEvaluator promotionRuleEvaluator;
    private final CouponValidator couponValidator;
    private final PromotionMapper promotionMapper;
    private final CouponRecordMapper couponRecordMapper;

    @Override
    public PriceCalculateResultVO calculatePrice(PriceCalculateDTO request) {
        log.info("开始计算订单价格，customerId: {}, totalAmount: {}", 
                request.getCustomerId(), request.getTotalAmount());
        
        // 获取生效的促销方案
        List<Long> productIds = request.getItems().stream()
                .map(PriceCalculateDTO.OrderItemDTO::getProductId)
                .collect(Collectors.toList());
        List<Promotion> activePromotions = promotionMapper.selectActivePromotions(
                request.getWarehouseId(), request.getCustomerId(), productIds);
        
        // 获取优惠券（如果提供了优惠券编号）
        CouponRecord couponRecord = null;
        if (request.getCouponNo() != null && !request.getCouponNo().isEmpty()) {
            couponRecord = couponRecordMapper.selectByCouponNo(request.getCouponNo());
        }
        
        // 执行价格计算
        PriceCalculateResultVO result = pricingEngine.calculate(request, activePromotions, couponRecord);
        
        log.info("订单价格计算完成，originalAmount: {}, finalAmount: {}", 
                result.getOriginalAmount(), result.getFinalAmount());
        return result;
    }

    @Override
    public List<PriceCalculateResultVO> batchCalculatePrice(List<PriceCalculateDTO> requests) {
        List<PriceCalculateResultVO> results = new ArrayList<>();
        for (PriceCalculateDTO request : requests) {
            try {
                PriceCalculateResultVO result = calculatePrice(request);
                results.add(result);
            } catch (Exception e) {
                log.error("批量计算价格失败，customerId: {}", request.getCustomerId(), e);
                // 创建错误结果
                PriceCalculateResultVO errorResult = new PriceCalculateResultVO();
                errorResult.setOriginalAmount(request.getTotalAmount());
                errorResult.setFinalAmount(request.getTotalAmount());
                errorResult.setTotalReduction(BigDecimal.ZERO);
                results.add(errorResult);
            }
        }
        return results;
    }

    @Override
    public boolean verifyCoupon(String couponNo, Long customerId, BigDecimal orderAmount) {
        CouponRecord record = couponRecordMapper.selectByCouponNo(couponNo);
        if (record == null) {
            return false;
        }
        
        CouponValidator.ValidationResult result = couponValidator.validate(record, customerId, orderAmount);
        return result.isValid();
    }

    @Override
    public List<String> getAvailableCoupons(Long customerId, BigDecimal orderAmount) {
        // 查询客户所有已发放的优惠券
        List<CouponRecord> records = couponRecordMapper.selectAvailableCouponsByCustomerId(customerId);
        
        List<String> availableCoupons = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (CouponRecord record : records) {
            // 验证状态
            if (!CouponRecordStatusEnum.ISSUED.getCode().equals(record.getStatus())) {
                continue;
            }
            
            // 验证有效期
            if (now.isBefore(record.getValidStartTime()) || now.isAfter(record.getValidEndTime())) {
                continue;
            }
            
            // 验证订单金额门槛
            if (record.getMinOrderAmount() != null 
                    && orderAmount.compareTo(record.getMinOrderAmount()) < 0) {
                continue;
            }
            
            availableCoupons.add(record.getCouponNo());
        }
        
        return availableCoupons;
    }
}
