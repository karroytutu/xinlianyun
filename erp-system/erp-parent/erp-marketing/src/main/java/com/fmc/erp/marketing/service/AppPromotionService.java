package com.fmc.erp.marketing.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.marketing.vo.app.AppPromotionVO;

import java.util.List;

/**
 * C端促销服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface AppPromotionService {

    /**
     * 获取当前有效的促销列表
     *
     * @return 有效促销列表
     */
    List<AppPromotionVO> getActivePromotions();

    /**
     * 分页获取当前有效的促销列表
     *
     * @param page 页码
     * @param size 每页大小
     * @return 分页结果
     */
    PageResult<AppPromotionVO> pageActivePromotions(Integer page, Integer size);
}
