package com.fmc.erp.basics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.basics.entity.BannerEntity;
import com.fmc.erp.basics.mapper.BannerMapper;
import com.fmc.erp.basics.service.IBannerService;
import com.fmc.erp.basics.vo.app.AppBannerVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 轮播图服务实现类
 * <p>
 * 提供小程序商城首页轮播图查询功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements IBannerService {

    private final BannerMapper bannerMapper;

    @Override
    public List<AppBannerVO> listActiveBanners() {
        LambdaQueryWrapper<BannerEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BannerEntity::getStatus, 1)
                .orderByAsc(BannerEntity::getSortOrder);
        List<BannerEntity> banners = bannerMapper.selectList(wrapper);
        return banners.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 将轮播图实体转换为C端VO
     */
    private AppBannerVO convertToVO(BannerEntity entity) {
        AppBannerVO vo = new AppBannerVO();
        vo.setId(entity.getId());
        vo.setTitle(entity.getTitle());
        vo.setImageUrl(entity.getImageUrl());
        vo.setLinkType(entity.getLinkType());
        vo.setLinkValue(entity.getLinkValue());
        vo.setSortOrder(entity.getSortOrder());
        return vo;
    }
}
