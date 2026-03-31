package com.fmc.erp.marketing.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.marketing.dto.CouponCreateDTO;
import com.fmc.erp.marketing.dto.CouponIssueDTO;
import com.fmc.erp.marketing.dto.CouponVerifyDTO;
import com.fmc.erp.marketing.service.ICouponService;
import com.fmc.erp.marketing.vo.CouponDetailVO;
import com.fmc.erp.marketing.vo.CouponRecordVO;
import com.fmc.erp.marketing.vo.CouponVerifyResultVO;
import com.fmc.erp.marketing.vo.CouponVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 优惠券控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/marketing/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final ICouponService couponService;

    /**
     * 分页查询优惠券模板
     *
     * @param couponNo   优惠券编号
     * @param couponName 优惠券名称
     * @param couponType 优惠券类型
     * @param status     状态
     * @param activityId 活动ID
     * @param page       页码
     * @param size       每页大小
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("marketing:coupon:list")
    public Result<PageResult<CouponVO>> pageCoupons(
            @RequestParam(required = false) String couponNo,
            @RequestParam(required = false) String couponName,
            @RequestParam(required = false) String couponType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long activityId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        log.info("分页查询优惠券请求，page: {}, size: {}", page, size);
        PageResult<CouponVO> result = couponService.pageCoupons(
                couponNo, couponName, couponType, status, activityId, page, size);
        return Result.success("查询成功", result);
    }

    /**
     * 查询优惠券详情
     *
     * @param id 优惠券ID
     * @return 优惠券详情
     */
    @GetMapping("/{id}")
    @RequirePermission("marketing:coupon:query")
    public Result<CouponDetailVO> getCouponById(@PathVariable Long id) {
        log.info("查询优惠券详情请求，id: {}", id);
        CouponDetailVO coupon = couponService.getCouponById(id);
        return Result.success("查询成功", coupon);
    }

    /**
     * 创建优惠券模板
     *
     * @param dto 优惠券创建DTO
     * @return 创建后的优惠券信息
     */
    @PostMapping
    @RequirePermission("marketing:coupon:create")
    @OperationLog(module = "优惠券管理", operation = "创建优惠券", logParams = true)
    public Result<CouponVO> createCoupon(@Valid @RequestBody CouponCreateDTO dto) {
        log.info("创建优惠券请求，couponName: {}", dto.getCouponName());
        CouponVO coupon = couponService.createCoupon(dto);
        return Result.success("创建成功", coupon);
    }

    /**
     * 更新优惠券模板
     *
     * @param id  优惠券ID
     * @param dto 优惠券更新DTO
     * @return 更新后的优惠券信息
     */
    @PutMapping("/{id}")
    @RequirePermission("marketing:coupon:update")
    @OperationLog(module = "优惠券管理", operation = "更新优惠券", logParams = true)
    public Result<CouponVO> updateCoupon(@PathVariable Long id, @Valid @RequestBody CouponCreateDTO dto) {
        log.info("更新优惠券请求，id: {}", id);
        CouponVO coupon = couponService.updateCoupon(id, dto);
        return Result.success("更新成功", coupon);
    }

    /**
     * 删除优惠券模板
     *
     * @param id 优惠券ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("marketing:coupon:delete")
    @OperationLog(module = "优惠券管理", operation = "删除优惠券")
    public Result<Void> deleteCoupon(@PathVariable Long id) {
        log.info("删除优惠券请求，id: {}", id);
        couponService.deleteCoupon(id);
        return Result.success("删除成功", null);
    }

    /**
     * 提交审批
     *
     * @param id 优惠券ID
     * @return 操作结果
     */
    @PutMapping("/{id}/submit")
    @RequirePermission("marketing:coupon:submit")
    @OperationLog(module = "优惠券管理", operation = "提交审批")
    public Result<Void> submitForApproval(@PathVariable Long id) {
        log.info("提交优惠券审批请求，id: {}", id);
        couponService.submitForApproval(id);
        return Result.success("提交成功", null);
    }

    /**
     * 审批优惠券
     *
     * @param id      优惠券ID
     * @param approved 是否通过
     * @param remark  备注
     * @return 操作结果
     */
    @PutMapping("/{id}/approve")
    @RequirePermission("marketing:coupon:approve")
    @OperationLog(module = "优惠券管理", operation = "审批优惠券", logParams = true)
    public Result<Void> approveCoupon(@PathVariable Long id,
                                       @RequestParam Boolean approved,
                                       @RequestParam(required = false) String remark) {
        log.info("审批优惠券请求，id: {}, approved: {}", id, approved);
        couponService.approveCoupon(id, approved, remark);
        return Result.success("审批完成", null);
    }

    /**
     * 发放优惠券
     *
     * @param id  优惠券ID
     * @param dto 发放DTO
     * @return 操作结果
     */
    @PostMapping("/{id}/issue")
    @RequirePermission("marketing:coupon:issue")
    @OperationLog(module = "优惠券管理", operation = "发放优惠券", logParams = true)
    public Result<Void> issueCoupon(@PathVariable Long id, @Valid @RequestBody CouponIssueDTO dto) {
        log.info("发放优惠券请求，id: {}", id);
        couponService.issueCoupon(id, dto);
        return Result.success("发放成功", null);
    }

    /**
     * 停止发放
     *
     * @param id 优惠券ID
     * @return 操作结果
     */
    @PutMapping("/{id}/stop-issue")
    @RequirePermission("marketing:coupon:stop")
    @OperationLog(module = "优惠券管理", operation = "停止发放优惠券")
    public Result<Void> stopIssue(@PathVariable Long id) {
        log.info("停止发放优惠券请求，id: {}", id);
        couponService.stopIssue(id);
        return Result.success("停止成功", null);
    }

    /**
     * 核销优惠券
     *
     * @param dto 核销DTO
     * @return 核销结果
     */
    @PostMapping("/verify")
    @RequirePermission("marketing:coupon:verify")
    @OperationLog(module = "优惠券管理", operation = "核销优惠券", logParams = true)
    public Result<CouponVerifyResultVO> verifyCoupon(@Valid @RequestBody CouponVerifyDTO dto) {
        log.info("核销优惠券请求，couponNo: {}", dto.getCouponNo());
        CouponVerifyResultVO result = couponService.verifyCoupon(dto);
        return Result.success("核销成功", result);
    }

    /**
     * 回滚优惠券核销
     *
     * @param couponNo 优惠券编号
     * @param orderNo  订单编号
     * @return 操作结果
     */
    @PutMapping("/rollback")
    @RequirePermission("marketing:coupon:rollback")
    @OperationLog(module = "优惠券管理", operation = "回滚优惠券核销")
    public Result<Void> rollbackCoupon(@RequestParam String couponNo, @RequestParam String orderNo) {
        log.info("回滚优惠券核销请求，couponNo: {}, orderNo: {}", couponNo, orderNo);
        couponService.rollbackCoupon(couponNo, orderNo);
        return Result.success("回滚成功", null);
    }

    /**
     * 查询客户的优惠券列表
     *
     * @param customerId 客户ID
     * @param status     状态
     * @return 优惠券列表
     */
    @GetMapping("/my-coupons")
    public Result<List<CouponRecordVO>> getMyCoupons(
            @RequestParam Long customerId,
            @RequestParam(required = false) String status) {
        log.info("查询客户优惠券请求，customerId: {}", customerId);
        List<CouponRecordVO> coupons = couponService.getMyCoupons(customerId, status);
        return Result.success("查询成功", coupons);
    }

    /**
     * 分页查询优惠券发放记录
     *
     * @param couponId   优惠券ID
     * @param customerId 客户ID
     * @param status     状态
     * @param orderNo    订单编号
     * @param page       页码
     * @param size       每页大小
     * @return 分页结果
     */
    @GetMapping("/records")
    @RequirePermission("marketing:coupon:records")
    public Result<PageResult<CouponRecordVO>> pageCouponRecords(
            @RequestParam(required = false) Long couponId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderNo,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        log.info("分页查询优惠券记录请求，page: {}, size: {}", page, size);
        PageResult<CouponRecordVO> result = couponService.pageCouponRecords(
                couponId, customerId, status, orderNo, page, size);
        return Result.success("查询成功", result);
    }
}
