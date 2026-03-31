package com.fmc.erp.system.controller.app;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.system.dto.app.RefreshTokenDTO;
import com.fmc.erp.system.dto.app.WxLoginDTO;
import com.fmc.erp.system.service.WxLoginService;
import com.fmc.erp.system.vo.app.AppLoginResultVO;
import com.fmc.erp.system.vo.app.AppProfileVO;
import com.fmc.erp.system.vo.app.AppRefreshTokenVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * C端认证控制器
 * <p>
 * 处理微信小程序登录、Token刷新、获取客户信息等认证相关接口
 * 所有接口路径前缀为 /app/auth
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Tag(name = "C端-认证接口", description = "微信小程序认证相关接口")
@RestController
@RequestMapping("/app/auth")
@RequiredArgsConstructor
public class AppAuthController {

    private final WxLoginService wxLoginService;

    /**
     * 微信小程序登录
     *
     * @param dto 微信登录请求
     * @return 登录响应（Token + 客户信息）
     */
    @Operation(summary = "微信小程序登录", description = "通过微信code换取openid并登录")
    @PostMapping("/wx-login")
    public Result<AppLoginResultVO> wxLogin(@Valid @RequestBody WxLoginDTO dto) {
        log.info("微信小程序登录请求: code={}", dto.getCode());
        AppLoginResultVO result = wxLoginService.wxLogin(dto);
        return Result.success("登录成功", result);
    }

    /**
     * 刷新Token
     *
     * @param dto 刷新Token请求
     * @return 新的Token响应
     */
    @Operation(summary = "刷新Token", description = "使用refreshToken获取新的accessToken")
    @PostMapping("/refresh")
    public Result<AppRefreshTokenVO> refreshToken(@Valid @RequestBody RefreshTokenDTO dto) {
        log.info("刷新Token请求");
        AppRefreshTokenVO result = wxLoginService.refreshToken(dto.getRefreshToken());
        return Result.success("刷新成功", result);
    }

    /**
     * 获取当前登录客户信息
     *
     * @param customerId 客户ID（由网关从Token中解析并通过Header传递）
     * @return 客户信息
     */
    @Operation(summary = "获取客户信息", description = "获取当前登录客户的详细信息")
    @GetMapping("/profile")
    public Result<AppProfileVO> getProfile(
            @RequestHeader(value = "X-Customer-Id", required = false) Long customerId) {
        
        log.info("获取客户信息请求: customerId={}", customerId);
        
        if (customerId == null) {
            log.warn("获取客户信息失败: 缺少X-Customer-Id Header");
            return Result.fail(110002, "Token无效或已过期");
        }
        
        AppProfileVO result = wxLoginService.getProfile(customerId);
        return Result.success("查询成功", result);
    }
}
