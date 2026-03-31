package com.fmc.erp.marketing.service;

import com.fmc.erp.marketing.dto.PriceCalculateDTO;
import com.fmc.erp.marketing.vo.PriceCalculateResultVO;

import java.util.List;

/**
 * 价格计算服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IPricingService {

    /**
     * 计算订单价格
     *
     * @param request 价格计算请求
     * @return 价格计算结果
     */
    PriceCalculateResultVO calculatePrice(PriceCalculateDTO request);

    /**
     * 批量计算订单价格
     *
     * @param requests 价格计算请求列表
     * @return 价格计算结果列表
     */
    List<PriceCalculateResultVO> batchCalculatePrice(List<PriceCalculateDTO> requests);

    /**
     * 验证优惠券是否可用
     *
     * @param couponNo    优惠券编号
     * @param customerId  客户ID
     * @param orderAmount 订单金额
     * @return 验证结果
     */
    boolean verifyCoupon(String couponNo, Long customerId, java.math.BigDecimal orderAmount);

    /**
     * 获取客户可用的优惠券列表
     *
     * @param customerId 客户ID
     * @param orderAmount 订单金额
     * @return 可用优惠券编号列表
     */
    List<String> getAvailableCoupons(Long customerId, java.math.BigDecimal orderAmount);
}
