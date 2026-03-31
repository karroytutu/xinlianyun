package com.fmc.erp.system.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.system.dto.RoleCreateDTO;
import com.fmc.erp.system.dto.RolePermissionDTO;
import com.fmc.erp.system.dto.RoleQueryDTO;
import com.fmc.erp.system.dto.RoleUpdateDTO;
import com.fmc.erp.system.service.IRoleService;
import com.fmc.erp.system.vo.RoleDetailVO;
import com.fmc.erp.system.vo.RoleVO;
import com.fmc.erp.system.vo.UserVO;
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
 * 角色控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/system/roles")
@RequiredArgsConstructor
public class RoleController {

    private final IRoleService roleService;

    /**
     * 分页查询角色
     *
     * @param roleCode 角色编码
     * @param roleName 角色名称
     * @param status   状态
     * @param page     页码
     * @param size     每页大小
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("system:role:list")
    public Result<PageResult<RoleVO>> pageRoles(
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        log.info("分页查询角色请求，page: {}, size: {}", page, size);
        RoleQueryDTO query = new RoleQueryDTO();
        query.setRoleCode(roleCode);
        query.setRoleName(roleName);
        query.setStatus(status);
        query.setPage(page);
        query.setSize(size);
        PageResult<RoleVO> result = roleService.pageRoles(query);
        return Result.success("查询成功", result);
    }

    /**
     * 查询角色详情
     *
     * @param id 角色ID
     * @return 角色详情
     */
    @GetMapping("/{id}")
    @RequirePermission("system:role:query")
    public Result<RoleDetailVO> getRoleById(@PathVariable Long id) {
        log.info("查询角色详情请求，id: {}", id);
        RoleDetailVO role = roleService.getRoleById(id);
        return Result.success("查询成功", role);
    }

    /**
     * 创建角色
     *
     * @param dto 角色创建DTO
     * @return 创建后的角色信息
     */
    @PostMapping
    @RequirePermission("system:role:create")
    @OperationLog(module = "角色管理", operation = "创建角色", logParams = true)
    public Result<RoleVO> createRole(@Valid @RequestBody RoleCreateDTO dto) {
        log.info("创建角色请求，roleCode: {}", dto.getRoleCode());
        RoleVO role = roleService.createRole(dto);
        return Result.success("创建成功", role);
    }

    /**
     * 更新角色
     *
     * @param id  角色ID
     * @param dto 角色更新DTO
     * @return 更新后的角色信息
     */
    @PutMapping("/{id}")
    @RequirePermission("system:role:update")
    @OperationLog(module = "角色管理", operation = "更新角色", logParams = true)
    public Result<RoleVO> updateRole(@PathVariable Long id, @Valid @RequestBody RoleUpdateDTO dto) {
        log.info("更新角色请求，id: {}", id);
        dto.setId(id);
        RoleVO role = roleService.updateRole(dto);
        return Result.success("更新成功", role);
    }

    /**
     * 删除角色
     *
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("system:role:delete")
    @OperationLog(module = "角色管理", operation = "删除角色")
    public Result<Void> deleteRole(@PathVariable Long id) {
        log.info("删除角色请求，id: {}", id);
        roleService.deleteRole(id);
        return Result.success("删除成功", null);
    }

    /**
     * 分配权限
     *
     * @param id  角色ID
     * @param dto 角色权限分配DTO
     * @return 操作结果
     */
    @PutMapping("/{id}/permissions")
    @RequirePermission("system:role:update")
    @OperationLog(module = "角色管理", operation = "分配权限", logParams = true)
    public Result<Void> assignPermissions(@PathVariable Long id, @Valid @RequestBody RolePermissionDTO dto) {
        log.info("分配权限请求，roleId: {}", id);
        dto.setRoleId(id);
        roleService.assignPermissions(dto);
        return Result.success("权限分配成功", null);
    }

    /**
     * 查询角色下的用户列表
     *
     * @param id 角色ID
     * @return 用户列表
     */
    @GetMapping("/{id}/users")
    @RequirePermission("system:role:query")
    public Result<List<UserVO>> listRoleUsers(@PathVariable Long id) {
        log.info("查询角色用户列表请求，roleId: {}", id);
        List<UserVO> users = roleService.listRoleUsers(id);
        return Result.success("查询成功", users);
    }
}
