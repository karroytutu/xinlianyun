package com.fmc.erp.marketing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.marketing.entity.Promotion;
import com.fmc.erp.marketing.vo.PromotionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 促销方案 Mapper 接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface PromotionMapper extends BaseMapper<Promotion> {

    /**
     * 分页查询促销方案
     *
     * @param page           分页参数
     * @param promotionNo    促销编号
     * @param promotionName  促销名称
     * @param promotionType  促销类型
     * @param status         状态
     * @param startTimeBegin 开始时间起
     * @param startTimeEnd   开始时间止
     * @param activityId     活动ID
     * @return 分页结果
     */
    Page<Promotion> selectPromotionPage(
            Page<Promotion> page,
            @Param("promotionNo") String promotionNo,
            @Param("promotionName") String promotionName,
            @Param("promotionType") String promotionType,
            @Param("status") String status,
            @Param("startTimeBegin") LocalDateTime startTimeBegin,
            @Param("startTimeEnd") LocalDateTime startTimeEnd,
            @Param("activityId") Long activityId);

    /**
     * 查询促销详情（含活动名称等关联信息）
     *
     * @param id 促销ID
     * @return 促销详情VO
     */
    PromotionVO selectPromotionDetailById(@Param("id") Long id);

    /**
     * 查询当前生效的促销列表
     *
     * @param warehouseId  仓库ID（可选）
     * @param customerId   客户ID（可选）
     * @param productIds   商品ID列表（可选）
     * @return 生效的促销列表
     */
    List<Promotion> selectActivePromotions(
            @Param("warehouseId") Long warehouseId,
            @Param("customerId") Long customerId,
            @Param("productIds") List<Long> productIds);

    /**
     * 根据商品ID查询生效的促销
     *
     * @param productId 商品ID
     * @return 生效的促销列表
     */
    List<Promotion> selectActivePromotionsByProductId(@Param("productId") Long productId);

    /**
     * 增加使用次数
     *
     * @param id 促销ID
     * @return 影响行数
     */
    int incrementUsedCount(@Param("id") Long id);

    /**
     * 查询C端有效促销列表（状态为ACTIVE且在有效期内）
     *
     * @return 有效促销列表
     */
    List<Promotion> selectActivePromotionsForApp();
}
