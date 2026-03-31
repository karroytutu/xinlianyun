package com.fmc.erp.marketing.controller.app;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.marketing.service.AppPromotionService;
import com.fmc.erp.marketing.vo.app.AppPromotionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C端促销接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Tag(name = "C端-促销接口", description = "小程序促销活动相关接口")
@RestController
@RequestMapping("/app/promotions")
@RequiredArgsConstructor
public class AppPromotionController {

    private final AppPromotionService appPromotionService;

    /**
     * 获取当前有效促销列表
     *
     * @param page 页码
     * @param size 每页大小
     * @return 促销列表
     */
    @Operation(summary = "有效促销列表", description = "获取当前有效的促销活动列表")
    @GetMapping
    public Result<PageResult<AppPromotionVO>> getActivePromotions(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @RequestHeader(value = "X-Customer-Id", required = false) Long customerId) {
        log.info("C端查询有效促销列表，page: {}, size: {}", page, size);
        PageResult<AppPromotionVO> result = appPromotionService.pageActivePromotions(page, size);
        return Result.success("查询成功", result);
    }
}
