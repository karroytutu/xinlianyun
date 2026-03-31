package com.fmc.erp.system.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.system.dto.MenuCreateDTO;
import com.fmc.erp.system.dto.MenuUpdateDTO;
import com.fmc.erp.system.service.IMenuService;
import com.fmc.erp.system.vo.MenuTreeVO;
import com.fmc.erp.system.vo.MenuVO;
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
 * 菜单控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/system/menus")
@RequiredArgsConstructor
public class MenuController {

    private final IMenuService menuService;

    /**
     * 查询完整菜单树
     *
     * @return 菜单树列表
     */
    @GetMapping("/tree")
    @RequirePermission("system:menu:list")
    public Result<List<MenuTreeVO>> getMenuTree() {
        log.info("查询菜单树请求");
        List<MenuTreeVO> tree = menuService.getMenuTree();
        return Result.success("查询成功", tree);
    }

    /**
     * 查询当前用户菜单树
     *
     * @return 菜单树列表
     */
    @GetMapping("/user")
    public Result<List<MenuTreeVO>> getUserMenuTree() {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new BizException(ResultCodeEnum.AUTH_FAILED);
        }
        log.info("查询当前用户菜单树，userId: {}", currentUserId);
        List<MenuTreeVO> tree = menuService.getUserMenuTree(currentUserId);
        return Result.success("查询成功", tree);
    }

    /**
     * 创建菜单
     *
     * @param dto 菜单创建DTO
     * @return 创建后的菜单信息
     */
    @PostMapping
    @RequirePermission("system:menu:create")
    @OperationLog(module = "菜单管理", operation = "创建菜单", logParams = true)
    public Result<MenuVO> createMenu(@Valid @RequestBody MenuCreateDTO dto) {
        log.info("创建菜单请求，menuCode: {}", dto.getMenuCode());
        MenuVO menu = menuService.createMenu(dto);
        return Result.success("创建成功", menu);
    }

    /**
     * 更新菜单
     *
     * @param id  菜单ID
     * @param dto 菜单更新DTO
     * @return 更新后的菜单信息
     */
    @PutMapping("/{id}")
    @RequirePermission("system:menu:update")
    @OperationLog(module = "菜单管理", operation = "更新菜单", logParams = true)
    public Result<MenuVO> updateMenu(@PathVariable Long id, @Valid @RequestBody MenuUpdateDTO dto) {
        log.info("更新菜单请求，id: {}", id);
        dto.setId(id);
        MenuVO menu = menuService.updateMenu(dto);
        return Result.success("更新成功", menu);
    }

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("system:menu:delete")
    @OperationLog(module = "菜单管理", operation = "删除菜单")
    public Result<Void> deleteMenu(@PathVariable Long id) {
        log.info("删除菜单请求，id: {}", id);
        menuService.deleteMenu(id);
        return Result.success("删除成功", null);
    }
}
