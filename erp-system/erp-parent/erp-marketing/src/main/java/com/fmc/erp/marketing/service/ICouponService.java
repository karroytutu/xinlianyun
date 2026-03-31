package com.fmc.erp.marketing.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.marketing.dto.CouponCreateDTO;
import com.fmc.erp.marketing.dto.CouponIssueDTO;
import com.fmc.erp.marketing.dto.CouponVerifyDTO;
import com.fmc.erp.marketing.vo.CouponDetailVO;
import com.fmc.erp.marketing.vo.CouponRecordVO;
import com.fmc.erp.marketing.vo.CouponVerifyResultVO;
import com.fmc.erp.marketing.vo.CouponVO;

import java.util.List;

/**
 * 优惠券服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface ICouponService {

    /**
     * 分页查询优惠券模板
     */
    PageResult<CouponVO> pageCoupons(String couponNo, String couponName, 
                                     String couponType, String status, 
                                     Long activityId, Integer page, Integer size);

    /**
     * 根据ID查询优惠券模板详情
     */
    CouponDetailVO getCouponById(Long id);

    /**
     * 创建优惠券模板
     */
    CouponVO createCoupon(CouponCreateDTO dto);

    /**
     * 更新优惠券模板
     */
    CouponVO updateCoupon(Long id, CouponCreateDTO dto);

    /**
     * 删除优惠券模板
     */
    void deleteCoupon(Long id);

    /**
     * 提交审批
     */
    void submitForApproval(Long id);

    /**
     * 审批优惠券模板
     */
    void approveCoupon(Long id, Boolean approved, String remark);

    /**
     * 发放优惠券
     */
    void issueCoupon(Long id, CouponIssueDTO dto);

    /**
     * 停止发放
     */
    void stopIssue(Long id);

    /**
     * 核销优惠券
     */
    CouponVerifyResultVO verifyCoupon(CouponVerifyDTO dto);

    /**
     * 回滚优惠券核销
     */
    void rollbackCoupon(String couponNo, String orderNo);

    /**
     * 查询客户的优惠券列表
     */
    List<CouponRecordVO> getMyCoupons(Long customerId, String status);

    /**
     * 分页查询优惠券发放记录
     */
    PageResult<CouponRecordVO> pageCouponRecords(Long couponId, Long customerId, 
                                                  String status, String orderNo,
                                                  Integer page, Integer size);
}
