package com.fmc.erp.marketing.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.marketing.entity.Promotion;
import com.fmc.erp.marketing.enums.PromotionTypeEnum;
import com.fmc.erp.marketing.mapper.PromotionMapper;
import com.fmc.erp.marketing.service.AppPromotionService;
import com.fmc.erp.marketing.vo.app.AppPromotionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * C端促销服务实现
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppPromotionServiceImpl implements AppPromotionService {

    private final PromotionMapper promotionMapper;

    @Override
    public List<AppPromotionVO> getActivePromotions() {
        List<Promotion> promotions = promotionMapper.selectActivePromotionsForApp();
        return promotions.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<AppPromotionVO> pageActivePromotions(Integer page, Integer size) {
        List<Promotion> promotions = promotionMapper.selectActivePromotionsForApp();
        
        // 手动分页
        int total = promotions.size();
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, total);
        
        List<AppPromotionVO> records;
        if (fromIndex >= total) {
            records = List.of();
        } else {
            records = promotions.subList(fromIndex, toIndex).stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
        }
        
        return PageResult.of(records, total, size, page);
    }

    /**
     * 转换为VO
     */
    private AppPromotionVO convertToVO(Promotion promotion) {
        AppPromotionVO vo = new AppPromotionVO();
        vo.setPromotionId(promotion.getId());
        vo.setPromotionName(promotion.getPromotionName());
        vo.setPromotionType(promotion.getPromotionType());
        vo.setDescription(promotion.getDescription());
        vo.setStartTime(promotion.getStartTime());
        vo.setEndTime(promotion.getEndTime());
        
        // 设置类型名称
        PromotionTypeEnum typeEnum = PromotionTypeEnum.fromCode(promotion.getPromotionType());
        if (typeEnum != null) {
            vo.setPromotionTypeName(typeEnum.getDesc());
        }
        
        // 解析规则配置生成规则描述
        vo.setRules(parseRuleConfig(promotion));
        
        return vo;
    }

    /**
     * 解析规则配置
     */
    private String parseRuleConfig(Promotion promotion) {
        Object ruleConfig = promotion.getRuleConfig();
        if (ruleConfig == null) {
            return null;
        }
        
        // 简单处理：根据促销类型生成描述
        String type = promotion.getPromotionType();
        if ("SPECIAL_PRICE".equals(type)) {
            return "特价促销";
        } else if ("FULL_REDUCTION".equals(type)) {
            return "满减优惠";
        } else if ("FULL_GIFT".equals(type)) {
            return "满赠活动";
        }
        
        return null;
    }
}
