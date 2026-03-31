package com.fmc.erp.marketing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.marketing.entity.CouponRecord;
import com.fmc.erp.marketing.vo.CouponRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 优惠券发放记录 Mapper 接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface CouponRecordMapper extends BaseMapper<CouponRecord> {

    /**
     * 查询优惠券记录详情
     *
     * @param id 记录ID
     * @return 优惠券记录详情VO
     */
    CouponRecordVO selectCouponRecordDetailById(@Param("id") Long id);

    /**
     * 查询客户可用的优惠券列表
     *
     * @param customerId 客户ID
     * @return 可用优惠券列表
     */
    List<CouponRecord> selectAvailableCouponsByCustomerId(@Param("customerId") Long customerId);

    /**
     * 查询客户已领取的优惠券数量
     *
     * @param couponId   优惠券模板ID
     * @param customerId 客户ID
     * @return 已领取数量
     */
    int countByCouponIdAndCustomerId(
            @Param("couponId") Long couponId,
            @Param("customerId") Long customerId);

    /**
     * 根据优惠券编号查询
     *
     * @param couponNo 优惠券编号
     * @return 优惠券记录
     */
    CouponRecord selectByCouponNo(@Param("couponNo") String couponNo);

    /**
     * 批量更新过期状态
     *
     * @return 影响行数
     */
    int batchUpdateExpiredStatus();

    /**
     * 核销优惠券
     *
     * @param id           记录ID
     * @param orderNo      订单编号
     * @param orderAmount  订单金额
     * @param discountAmount 优惠金额
     * @param usedBy       使用人ID
     * @return 影响行数
     */
    int useCoupon(
            @Param("id") Long id,
            @Param("orderNo") String orderNo,
            @Param("orderAmount") java.math.BigDecimal orderAmount,
            @Param("discountAmount") java.math.BigDecimal discountAmount,
            @Param("usedBy") Long usedBy);

    /**
     * 回滚优惠券核销
     *
     * @param couponNo 优惠券编号
     * @param orderNo  订单编号
     * @param reason   回滚原因
     * @return 影响行数
     */
    int rollbackCoupon(
            @Param("couponNo") String couponNo,
            @Param("orderNo") String orderNo,
            @Param("reason") String reason);

    /**
     * 分页查询客户的优惠券列表（C端用）
     *
     * @param customerId 客户ID
     * @param status     状态：ISSUED/USED/EXPIRED，为空查询全部
     * @return 优惠券记录列表
     */
    List<CouponRecord> selectMyCouponsByCustomerId(
            @Param("customerId") Long customerId,
            @Param("status") String status);
}
