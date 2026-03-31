package com.fmc.erp.marketing.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.marketing.entity.CouponRecord;
import com.fmc.erp.marketing.vo.CouponRecordVO;

import java.util.List;

/**
 * 优惠券记录服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface ICouponRecordService {

    /**
     * 根据ID查询优惠券记录
     */
    CouponRecord getById(Long id);

    /**
     * 根据优惠券编号查询
     */
    CouponRecord getByCouponNo(String couponNo);

    /**
     * 查询客户的优惠券列表
     */
    List<CouponRecordVO> getCustomerCoupons(Long customerId, String status);

    /**
     * 分页查询优惠券记录
     */
    PageResult<CouponRecordVO> pageRecords(Long couponId, Long customerId, String status, Integer page, Integer size);

    /**
     * 批量发放优惠券
     */
    void batchIssue(Long couponId, List<Long> customerIds, String issueType);

    /**
     * 核销优惠券
     */
    void useCoupon(Long recordId, String orderNo, Long usedBy);

    /**
     * 回滚优惠券核销
     */
    void rollbackCoupon(String couponNo, String orderNo);

    /**
     * 更新过期状态
     */
    int updateExpiredStatus();
}
