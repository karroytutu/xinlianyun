package com.fmc.erp.basics.service;

import com.fmc.erp.basics.vo.app.AppBannerVO;

import java.util.List;

/**
 * 轮播图服务接口
 * <p>
 * 提供小程序商城首页轮播图查询功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IBannerService {

    /**
     * C端：获取已启用的轮播图列表
     * <p>
     * 只返回状态为启用（status=1）的轮播图，按排序号升序
     * </p>
     *
     * @return 轮播图列表
     */
    List<AppBannerVO> listActiveBanners();
}
