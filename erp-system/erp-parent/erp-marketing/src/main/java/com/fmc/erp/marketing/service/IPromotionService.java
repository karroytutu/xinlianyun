package com.fmc.erp.marketing.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.marketing.dto.PromotionApproveDTO;
import com.fmc.erp.marketing.dto.PromotionCreateDTO;
import com.fmc.erp.marketing.dto.PromotionUpdateDTO;
import com.fmc.erp.marketing.entity.Promotion;
import com.fmc.erp.marketing.vo.PromotionDetailVO;
import com.fmc.erp.marketing.vo.PromotionVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 促销方案服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IPromotionService {

    /**
     * 分页查询促销方案
     */
    PageResult<PromotionVO> pagePromotions(String promotionNo, String promotionName, 
                                           String promotionType, String status,
                                           LocalDateTime startTimeBegin, LocalDateTime startTimeEnd,
                                           Long activityId, Integer page, Integer size);

    /**
     * 根据ID查询促销方案详情
     */
    PromotionDetailVO getPromotionById(Long id);

    /**
     * 创建促销方案
     */
    PromotionVO createPromotion(PromotionCreateDTO dto);

    /**
     * 更新促销方案
     */
    PromotionVO updatePromotion(Long id, PromotionUpdateDTO dto);

    /**
     * 删除促销方案
     */
    void deletePromotion(Long id);

    /**
     * 提交审批
     */
    void submitForApproval(Long id);

    /**
     * 审批促销方案
     */
    void approvePromotion(Long id, PromotionApproveDTO dto);

    /**
     * 激活促销方案
     */
    void activatePromotion(Long id);

    /**
     * 暂停促销方案
     */
    void suspendPromotion(Long id, String remark);

    /**
     * 结束促销方案
     */
    void finishPromotion(Long id);

    /**
     * 查询生效中的促销方案
     */
    List<Promotion> getActivePromotions(Long warehouseId, Long customerId, List<Long> productIds);
}
