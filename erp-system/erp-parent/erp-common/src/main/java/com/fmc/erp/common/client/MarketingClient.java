package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.marketing.PriceCalculateRequestDTO;
import com.fmc.erp.common.dto.marketing.PriceCalculateResultDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 营销服务 Feign Client
 * <p>
 * 提供促销价格计算、优惠券验证等接口，供其他微服务调用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "marketing-svc", contextId = "marketingClient")
public interface MarketingClient {

    /**
     * 计算订单价格
     *
     * @param request 价格计算请求
     * @return 价格计算结果
     */
    @PostMapping("/marketing/internal/promotions/calculate")
    Result<PriceCalculateResultDTO> calculatePrice(@RequestBody PriceCalculateRequestDTO request);

    /**
     * 批量计算订单价格
     *
     * @param requests 价格计算请求列表
     * @return 价格计算结果列表
     */
    @PostMapping("/marketing/internal/promotions/calculate-batch")
    Result<List<PriceCalculateResultDTO>> batchCalculatePrice(@RequestBody List<PriceCalculateRequestDTO> requests);

    /**
     * 验证优惠券
     *
     * @param couponNo    优惠券编号
     * @param customerId  客户ID
     * @param orderAmount 订单金额
     * @return 验证结果
     */
    @GetMapping("/marketing/internal/coupons/verify")
    Result<Boolean> verifyCoupon(
            @RequestParam("couponNo") String couponNo,
            @RequestParam("customerId") Long customerId,
            @RequestParam("orderAmount") BigDecimal orderAmount);

    /**
     * 获取客户可用的优惠券列表
     *
     * @param customerId  客户ID
     * @param orderAmount 订单金额
     * @return 可用优惠券编号列表
     */
    @GetMapping("/marketing/internal/coupons/available")
    Result<List<String>> getAvailableCoupons(
            @RequestParam("customerId") Long customerId,
            @RequestParam("orderAmount") BigDecimal orderAmount);
}
