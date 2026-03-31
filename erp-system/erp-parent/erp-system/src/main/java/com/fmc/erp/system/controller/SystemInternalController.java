package com.fmc.erp.system.controller;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.system.service.IPermissionService;
import com.fmc.erp.system.service.IUserService;
import com.fmc.erp.system.vo.UserDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统服务内部接口控制器
 * <p>
 * 供其他微服务内部调用，不需要鉴权
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/system/internal")
@RequiredArgsConstructor
public class SystemInternalController {

    private final IUserService userService;
    private final IPermissionService permissionService;

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/users/{id}")
    public Result<Map<String, Object>> getUserById(@PathVariable Long id) {
        log.info("内部接口-查询用户请求，id: {}", id);
        UserDetailVO user = userService.getUserById(id);
        Map<String, Object> userMap = convertToUserMap(user);
        return Result.success("查询成功", userMap);
    }

    /**
     * 批量查询用户
     *
     * @param userIds 用户ID列表
     * @return 用户列表
     */
    @PostMapping("/users/batch")
    public Result<List<Map<String, Object>>> batchGetUsers(@RequestBody List<Long> userIds) {
        log.info("内部接口-批量查询用户请求，size: {}", userIds != null ? userIds.size() : 0);
        // 批量查询用户，这里简单实现为逐个查询
        // 实际项目中可以在Service层实现批量查询方法
        List<Map<String, Object>> users = userIds != null ? userIds.stream()
                .map(id -> {
                    try {
                        UserDetailVO user = userService.getUserById(id);
                        return convertToUserMap(user);
                    } catch (Exception e) {
                        log.warn("查询用户失败，id: {}", id);
                        return null;
                    }
                })
                .filter(user -> user != null)
                .toList() : Collections.emptyList();
        return Result.success("查询成功", users);
    }

    /**
     * 查询用户权限列表
     *
     * @param id 用户ID
     * @return 权限编码列表
     */
    @GetMapping("/users/{id}/permissions")
    public Result<List<String>> getUserPermissions(@PathVariable Long id) {
        log.info("内部接口-查询用户权限请求，userId: {}", id);
        List<String> permissions = permissionService.getUserPermissions(id);
        return Result.success("查询成功", permissions);
    }

    /**
     * 权限校验
     *
     * @param userId         用户ID
     * @param permissionCode 权限编码
     * @return 校验结果
     */
    @PostMapping("/permissions/check")
    public Result<Map<String, Object>> checkPermission(
            @RequestParam Long userId,
            @RequestParam String permissionCode) {
        log.info("内部接口-权限校验请求，userId: {}, permissionCode: {}", userId, permissionCode);
        boolean hasPermission = permissionService.checkPermission(userId, permissionCode);
        Map<String, Object> result = new HashMap<>();
        result.put("hasPermission", hasPermission);
        result.put("dataScope", "ALL"); // 默认数据权限范围，实际应从角色中获取
        return Result.success("校验成功", result);
    }

    /**
     * 查询组织信息
     * <p>
     * 暂时返回空，后续对接basics-svc
     * </p>
     *
     * @param id 组织ID
     * @return 组织信息
     */
    @GetMapping("/organizations/{id}")
    public Result<Map<String, Object>> getOrganization(@PathVariable Long id) {
        log.info("内部接口-查询组织请求，id: {}", id);
        // 暂时返回空，后续对接basics-svc
        return Result.success("查询成功", null);
    }

    /**
     * 查询组织树
     * <p>
     * 暂时返回空，后续对接basics-svc
     * </p>
     *
     * @param orgType 组织类型（可选）
     * @return 组织树
     */
    @GetMapping("/organizations/tree")
    public Result<List<Map<String, Object>>> getOrganizationTree(
            @RequestParam(required = false) Integer orgType) {
        log.info("内部接口-查询组织树请求，orgType: {}", orgType);
        // 暂时返回空列表，后续对接basics-svc
        return Result.success("查询成功", Collections.emptyList());
    }

    /**
     * 将UserDetailVO转换为Map
     *
     * @param user 用户详情
     * @return 用户Map
     */
    private Map<String, Object> convertToUserMap(UserDetailVO user) {
        if (user == null) {
            return null;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("realName", user.getRealName());
        map.put("phone", user.getPhone());
        map.put("email", user.getEmail());
        map.put("avatar", user.getAvatar());
        map.put("orgId", user.getOrgId());
        map.put("orgName", user.getOrgName());
        map.put("status", user.getStatus());
        return map;
    }
}
