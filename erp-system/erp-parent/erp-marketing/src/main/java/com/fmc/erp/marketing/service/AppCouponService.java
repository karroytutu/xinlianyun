package com.fmc.erp.marketing.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.marketing.vo.app.AppCouponVO;
import com.fmc.erp.marketing.vo.app.AppMyCouponVO;

/**
 * C端优惠券服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface AppCouponService {

    /**
     * 获取可领取的优惠券列表
     *
     * @param customerId 客户ID
     * @param page       页码
     * @param size       每页大小
     * @return 分页结果
     */
    PageResult<AppCouponVO> getClaimableCoupons(Long customerId, Integer page, Integer size);

    /**
     * 领取优惠券
     *
     * @param couponId   优惠券ID
     * @param customerId 客户ID
     * @return 优惠券记录ID
     */
    Long claimCoupon(Long couponId, Long customerId);

    /**
     * 获取我的优惠券列表
     *
     * @param customerId 客户ID
     * @param status     状态：UNUSED/USED/EXPIRED，为空查询全部
     * @param page       页码
     * @param size       每页大小
     * @return 分页结果
     */
    PageResult<AppMyCouponVO> getMyCoupons(Long customerId, String status, Integer page, Integer size);
}
