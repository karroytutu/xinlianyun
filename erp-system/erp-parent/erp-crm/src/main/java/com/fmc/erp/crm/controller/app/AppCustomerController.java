package com.fmc.erp.crm.controller.app;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.crm.dto.app.AppUpdateProfileDTO;
import com.fmc.erp.crm.service.IAppCustomerService;
import com.fmc.erp.crm.vo.app.AppCustomerProfileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * C端客户接口
 * <p>
 * 提供C端客户自助管理相关API接口
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Tag(name = "C端-客户接口", description = "小程序客户信息相关接口")
@RestController
@RequestMapping("/app/customer")
@RequiredArgsConstructor
public class AppCustomerController {

    private final IAppCustomerService appCustomerService;

    /**
     * 获取客户信息
     * <p>
     * 从请求Header X-Customer-Id获取客户ID
     * </p>
     *
     * @param customerId 客户ID（从Header获取）
     * @return 客户信息
     */
    @Operation(summary = "获取客户信息", description = "获取当前登录客户的详细信息")
    @GetMapping("/profile")
    public Result<AppCustomerProfileVO> getProfile(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId) {
        log.info("获取客户信息请求, customerId: {}", customerId);
        AppCustomerProfileVO profile = appCustomerService.getProfile(customerId);
        return Result.success("查询成功", profile);
    }

    /**
     * 更新客户信息
     * <p>
     * 客户只能修改部分字段：phone, email, avatar, contactName
     * 不能修改信用额度等敏感字段
     * </p>
     *
     * @param customerId 客户ID（从Header获取）
     * @param dto        更新DTO
     * @return 操作结果
     */
    @Operation(summary = "更新客户信息", description = "更新当前登录客户的信息")
    @PutMapping("/profile")
    public Result<Void> updateProfile(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId,
            @Valid @RequestBody AppUpdateProfileDTO dto) {
        log.info("更新客户信息请求, customerId: {}", customerId);
        appCustomerService.updateProfile(customerId, dto);
        return Result.success("更新成功", null);
    }
}
