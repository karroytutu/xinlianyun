package com.fmc.erp.system.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.system.dto.PermissionCreateDTO;
import com.fmc.erp.system.dto.PermissionUpdateDTO;
import com.fmc.erp.system.service.IPermissionService;
import com.fmc.erp.system.vo.PermissionTreeVO;
import com.fmc.erp.system.vo.PermissionVO;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 权限控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/system/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final IPermissionService permissionService;

    /**
     * 查询权限树
     *
     * @return 权限树列表
     */
    @GetMapping("/tree")
    @RequirePermission("system:permission:list")
    public Result<List<PermissionTreeVO>> getPermissionTree() {
        log.info("查询权限树请求");
        List<PermissionTreeVO> tree = permissionService.getPermissionTree();
        return Result.success("查询成功", tree);
    }

    /**
     * 创建权限
     *
     * @param dto 权限创建DTO
     * @return 创建后的权限信息
     */
    @PostMapping
    @RequirePermission("system:permission:create")
    @OperationLog(module = "权限管理", operation = "创建权限", logParams = true)
    public Result<PermissionVO> createPermission(@Valid @RequestBody PermissionCreateDTO dto) {
        log.info("创建权限请求，permissionCode: {}", dto.getPermissionCode());
        PermissionVO permission = permissionService.createPermission(dto);
        return Result.success("创建成功", permission);
    }

    /**
     * 更新权限
     *
     * @param id  权限ID
     * @param dto 权限更新DTO
     * @return 更新后的权限信息
     */
    @PutMapping("/{id}")
    @RequirePermission("system:permission:update")
    @OperationLog(module = "权限管理", operation = "更新权限", logParams = true)
    public Result<PermissionVO> updatePermission(@PathVariable Long id, @Valid @RequestBody PermissionUpdateDTO dto) {
        log.info("更新权限请求，id: {}", id);
        dto.setId(id);
        PermissionVO permission = permissionService.updatePermission(dto);
        return Result.success("更新成功", permission);
    }

    /**
     * 删除权限
     *
     * @param id 权限ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("system:permission:delete")
    @OperationLog(module = "权限管理", operation = "删除权限")
    public Result<Void> deletePermission(@PathVariable Long id) {
        log.info("删除权限请求，id: {}", id);
        permissionService.deletePermission(id);
        return Result.success("删除成功", null);
    }
}
