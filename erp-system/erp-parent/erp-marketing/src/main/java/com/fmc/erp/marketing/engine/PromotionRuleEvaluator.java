package com.fmc.erp.marketing.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fmc.erp.marketing.dto.PriceCalculateDTO;
import com.fmc.erp.marketing.entity.Promotion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 促销规则评估器
 * <p>
 * 负责解析促销规则JSON配置并评估促销是否适用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PromotionRuleEvaluator {

    private final ObjectMapper objectMapper;

    /**
     * 判断促销是否适用于当前订单
     *
     * @param promotion 促销方案
     * @param request   价格计算请求
     * @return 是否适用
     */
    public boolean isApplicable(Promotion promotion, PriceCalculateDTO request) {
        try {
            // 检查适用范围
            String applicableScope = promotion.getApplicableScope();
            if (applicableScope == null || "ALL".equals(applicableScope)) {
                return true;
            }

            // 检查仓库
            if (promotion.getWarehouseIds() != null && !promotion.getWarehouseIds().isEmpty()) {
                if (!promotion.getWarehouseIds().contains(request.getWarehouseId())) {
                    return false;
                }
            }

            // 检查客户
            if (promotion.getCustomerIds() != null && !promotion.getCustomerIds().isEmpty()) {
                if (!promotion.getCustomerIds().contains(request.getCustomerId())) {
                    return false;
                }
            }

            // 检查客户等级
            if (promotion.getCustomerLevelIds() != null && !promotion.getCustomerLevelIds().isEmpty()) {
                if (request.getCustomerLevelId() == null || 
                        !promotion.getCustomerLevelIds().contains(request.getCustomerLevelId())) {
                    return false;
                }
            }

            return true;
        } catch (Exception e) {
            log.error("评估促销适用性失败, promotionId: {}", promotion.getId(), e);
            return false;
        }
    }

    /**
     * 提取特价促销的商品特价映射
     *
     * @param promotion 促销方案
     * @return 商品ID到特价的映射
     */
    @SuppressWarnings("unchecked")
    public Map<Long, BigDecimal> extractSpecialPrices(Promotion promotion) {
        try {
            Object ruleConfig = promotion.getRuleConfig();
            if (ruleConfig == null) {
                return Collections.emptyMap();
            }

            Map<String, Object> config;
            if (ruleConfig instanceof Map) {
                config = (Map<String, Object>) ruleConfig;
            } else {
                config = objectMapper.convertValue(ruleConfig, Map.class);
            }

            List<Map<String, Object>> productPrices = (List<Map<String, Object>>) config.get("productPrices");
            if (productPrices == null) {
                return Collections.emptyMap();
            }

            return productPrices.stream()
                    .collect(Collectors.toMap(
                            p -> Long.valueOf(p.get("productId").toString()),
                            p -> new BigDecimal(p.get("specialPrice").toString()),
                            (v1, v2) -> v1  // 处理冲突时取第一个
                    ));
        } catch (Exception e) {
            log.error("提取特价配置失败, promotionId: {}", promotion.getId(), e);
            return Collections.emptyMap();
        }
    }

    /**
     * 计算满减金额
     *
     * @param promotion   促销方案
     * @param orderAmount 订单金额
     * @return 减免金额
     */
    @SuppressWarnings("unchecked")
    public BigDecimal calculateFullReduction(Promotion promotion, BigDecimal orderAmount) {
        try {
            Object ruleConfig = promotion.getRuleConfig();
            if (ruleConfig == null) {
                return BigDecimal.ZERO;
            }

            Map<String, Object> config;
            if (ruleConfig instanceof Map) {
                config = (Map<String, Object>) ruleConfig;
            } else {
                config = objectMapper.convertValue(ruleConfig, Map.class);
            }

            List<Map<String, Object>> rules = (List<Map<String, Object>>) config.get("rules");
            if (rules == null || rules.isEmpty()) {
                return BigDecimal.ZERO;
            }

            // 找到满足条件的最高档位
            BigDecimal maxReduction = BigDecimal.ZERO;
            BigDecimal maxThreshold = BigDecimal.ZERO;

            for (Map<String, Object> rule : rules) {
                BigDecimal threshold = new BigDecimal(rule.get("threshold").toString());
                BigDecimal reduction = new BigDecimal(rule.get("reduction").toString());

                if (orderAmount.compareTo(threshold) >= 0 && threshold.compareTo(maxThreshold) > 0) {
                    maxThreshold = threshold;
                    maxReduction = reduction;
                }
            }

            // 检查最大减免限制
            BigDecimal maxReductionLimit = config.get("maxReduction") != null 
                    ? new BigDecimal(config.get("maxReduction").toString()) 
                    : null;
            
            if (maxReductionLimit != null && maxReduction.compareTo(maxReductionLimit) > 0) {
                maxReduction = maxReductionLimit;
            }

            return maxReduction;
        } catch (Exception e) {
            log.error("计算满减金额失败, promotionId: {}", promotion.getId(), e);
            return BigDecimal.ZERO;
        }
    }
}
