package com.fmc.erp.marketing.controller;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.marketing.dto.PriceCalculateDTO;
import com.fmc.erp.marketing.entity.Promotion;
import com.fmc.erp.marketing.service.IPricingService;
import com.fmc.erp.marketing.service.IPromotionService;
import com.fmc.erp.marketing.vo.PriceCalculateResultVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * 营销服务内部接口控制器
 * <p>
 * 提供给其他微服务调用的内部接口
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/marketing/internal")
@RequiredArgsConstructor
public class InternalController {

    private final IPricingService pricingService;
    private final IPromotionService promotionService;

    /**
     * 计算订单价格
     *
     * @param request 价格计算请求
     * @return 价格计算结果
     */
    @PostMapping("/promotions/calculate")
    public Result<PriceCalculateResultVO> calculatePrice(@Valid @RequestBody PriceCalculateDTO request) {
        log.info("内部接口-计算订单价格，customerId: {}", request.getCustomerId());
        PriceCalculateResultVO result = pricingService.calculatePrice(request);
        return Result.success(result);
    }

    /**
     * 批量计算订单价格
     *
     * @param requests 价格计算请求列表
     * @return 价格计算结果列表
     */
    @PostMapping("/promotions/calculate-batch")
    public Result<List<PriceCalculateResultVO>> batchCalculatePrice(
            @Valid @RequestBody List<PriceCalculateDTO> requests) {
        log.info("内部接口-批量计算订单价格，请求数量: {}", requests.size());
        List<PriceCalculateResultVO> results = pricingService.batchCalculatePrice(requests);
        return Result.success(results);
    }

    /**
     * 验证优惠券
     *
     * @param couponNo    优惠券编号
     * @param customerId  客户ID
     * @param orderAmount 订单金额
     * @return 验证结果
     */
    @GetMapping("/coupons/verify")
    public Result<Boolean> verifyCoupon(
            @RequestParam String couponNo,
            @RequestParam Long customerId,
            @RequestParam BigDecimal orderAmount) {
        log.info("内部接口-验证优惠券，couponNo: {}, customerId: {}", couponNo, customerId);
        boolean valid = pricingService.verifyCoupon(couponNo, customerId, orderAmount);
        return Result.success(valid);
    }

    /**
     * 获取客户可用的优惠券列表
     *
     * @param customerId  客户ID
     * @param orderAmount 订单金额
     * @return 可用优惠券编号列表
     */
    @GetMapping("/coupons/available")
    public Result<List<String>> getAvailableCoupons(
            @RequestParam Long customerId,
            @RequestParam BigDecimal orderAmount) {
        log.info("内部接口-获取可用优惠券，customerId: {}", customerId);
        List<String> coupons = pricingService.getAvailableCoupons(customerId, orderAmount);
        return Result.success(coupons);
    }

    /**
     * 查询生效的促销方案
     *
     * @param warehouseId 仓库ID
     * @param customerId  客户ID
     * @param productIds  商品ID列表
     * @return 促销方案列表
     */
    @GetMapping("/promotions/active")
    public Result<List<Promotion>> getActivePromotions(
            @RequestParam Long warehouseId,
            @RequestParam Long customerId,
            @RequestParam List<Long> productIds) {
        log.info("内部接口-查询生效促销，warehouseId: {}, customerId: {}", warehouseId, customerId);
        List<Promotion> promotions = promotionService.getActivePromotions(warehouseId, customerId, productIds);
        return Result.success(promotions);
    }
}
