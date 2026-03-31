package com.fmc.erp.marketing.controller.app;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.marketing.service.AppCouponService;
import com.fmc.erp.marketing.vo.app.AppCouponVO;
import com.fmc.erp.marketing.vo.app.AppMyCouponVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * C端优惠券接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Tag(name = "C端-优惠券接口", description = "小程序优惠券相关接口")
@RestController
@RequestMapping("/app/coupons")
@RequiredArgsConstructor
public class AppCouponController {

    private final AppCouponService appCouponService;

    /**
     * 获取可领取的优惠券列表
     *
     * @param page       页码
     * @param size       每页大小
     * @param customerId 客户ID（从Header获取）
     * @return 可领取优惠券列表
     */
    @Operation(summary = "可领取优惠券列表", description = "获取当前可领取的优惠券列表")
    @GetMapping
    public Result<PageResult<AppCouponVO>> getClaimableCoupons(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @RequestHeader("X-Customer-Id") Long customerId) {
        log.info("C端查询可领取优惠券列表，customerId: {}, page: {}, size: {}", customerId, page, size);
        PageResult<AppCouponVO> result = appCouponService.getClaimableCoupons(customerId, page, size);
        return Result.success("查询成功", result);
    }

    /**
     * 领取优惠券
     *
     * @param id         优惠券ID
     * @param customerId 客户ID（从Header获取）
     * @return 领取结果
     */
    @Operation(summary = "领取优惠券", description = "领取指定优惠券")
    @PostMapping("/{id}/claim")
    public Result<Map<String, Object>> claimCoupon(
            @Parameter(description = "优惠券ID") @PathVariable Long id,
            @RequestHeader("X-Customer-Id") Long customerId) {
        log.info("C端领取优惠券，customerId: {}, couponId: {}", customerId, id);
        Long recordId = appCouponService.claimCoupon(id, customerId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("recordId", recordId);
        
        return Result.success("领取成功", data);
    }

    /**
     * 获取我的优惠券列表
     *
     * @param status     状态：UNUSED/USED/EXPIRED
     * @param page       页码
     * @param size       每页大小
     * @param customerId 客户ID（从Header获取）
     * @return 我的优惠券列表
     */
    @Operation(summary = "我的优惠券列表", description = "获取当前客户的优惠券列表")
    @GetMapping("/mine")
    public Result<PageResult<AppMyCouponVO>> getMyCoupons(
            @Parameter(description = "状态：UNUSED/USED/EXPIRED") @RequestParam(required = false) String status,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @RequestHeader("X-Customer-Id") Long customerId) {
        log.info("C端查询我的优惠券列表，customerId: {}, status: {}, page: {}, size: {}", 
                customerId, status, page, size);
        PageResult<AppMyCouponVO> result = appCouponService.getMyCoupons(customerId, status, page, size);
        return Result.success("查询成功", result);
    }
}
