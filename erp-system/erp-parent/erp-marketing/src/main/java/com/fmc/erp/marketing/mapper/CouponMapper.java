package com.fmc.erp.marketing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.marketing.entity.Coupon;
import com.fmc.erp.marketing.vo.CouponVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 优惠券模板 Mapper 接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {

    /**
     * 查询优惠券详情（含活动名称等关联信息）
     *
     * @param id 优惠券ID
     * @return 优惠券详情VO
     */
    CouponVO selectCouponDetailById(@Param("id") Long id);

    /**
     * 批量更新优惠券状态
     *
     * @param ids    优惠券ID列表
     * @param status 目标状态
     * @return 影响行数
     */
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") String status);

    /**
     * 增加已发放数量
     *
     * @param id     优惠券ID
     * @param amount 增加数量
     * @return 影响行数
     */
    int incrementIssuedQuantity(@Param("id") Long id, @Param("amount") Integer amount);

    /**
     * 增加已使用数量
     *
     * @param id 优惠券ID
     * @return 影响行数
     */
    int incrementUsedQuantity(@Param("id") Long id);

    /**
     * 查询C端可领取的优惠券列表
     * 条件：状态为APPROVED或RELEASING，在发放时间内，且尚有余量
     *
     * @return 可领取优惠券列表
     */
    List<Coupon> selectClaimableCoupons();

    /**
     * 尝试增加已发放数量（乐观锁）
     * 只有当 issued_quantity < total_quantity 时才更新
     *
     * @param id 优惠券ID
     * @return 影响行数，1表示成功，0表示库存不足
     */
    int tryIncrementIssuedQuantity(@Param("id") Long id);
}