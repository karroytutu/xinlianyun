package com.fmc.erp.basics.controller.app;

import com.fmc.erp.basics.service.IBannerService;
import com.fmc.erp.basics.vo.app.AppBannerVO;
import com.fmc.erp.common.domain.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C端轮播图控制器
 * <p>
 * 提供小程序商城首页轮播图查询接口，无需B端权限注解
 * C端鉴权由网关 AppAuthGlobalFilter 统一处理
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/app/banners")
@RequiredArgsConstructor
public class AppBannerController {

    private final IBannerService bannerService;

    /**
     * 获取首页轮播图列表
     * <p>
     * 只返回已启用（status=1）的轮播图，按排序号升序
     * </p>
     *
     * @return 轮播图列表
     */
    @GetMapping
    public Result<List<AppBannerVO>> listBanners() {
        log.info("C端查询首页轮播图列表");
        List<AppBannerVO> banners = bannerService.listActiveBanners();
        return Result.success("查询成功", banners);
    }
}
