package com.fmc.erp.basics.controller;

import com.fmc.erp.basics.dto.OrganizationCreateDTO;
import com.fmc.erp.basics.dto.OrganizationUpdateDTO;
import com.fmc.erp.basics.service.IOrganizationService;
import com.fmc.erp.basics.vo.OrganizationTreeVO;
import com.fmc.erp.basics.vo.OrganizationVO;
import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.Result;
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
 * 组织控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/basics/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final IOrganizationService organizationService;

    /**
     * 查询组织树
     *
     * @return 组织树列表
     */
    @GetMapping("/tree")
    @RequirePermission("basics:org:list")
    public Result<List<OrganizationTreeVO>> getOrganizationTree() {
        log.info("查询组织树请求");
        List<OrganizationTreeVO> tree = organizationService.getOrganizationTree();
        return Result.success("查询成功", tree);
    }

    /**
     * 根据ID查询组织
     *
     * @param id 组织ID
     * @return 组织详情
     */
    @GetMapping("/{id}")
    @RequirePermission("basics:org:query")
    public Result<OrganizationVO> getOrganizationById(@PathVariable Long id) {
        log.info("查询组织详情请求，id: {}", id);
        OrganizationVO organization = organizationService.getOrganizationById(id);
        return Result.success("查询成功", organization);
    }

    /**
     * 创建组织
     *
     * @param dto 组织创建DTO
     * @return 创建后的组织信息
     */
    @PostMapping
    @RequirePermission("basics:org:create")
    @OperationLog(module = "组织管理", operation = "创建组织", logParams = true)
    public Result<OrganizationVO> createOrganization(@Valid @RequestBody OrganizationCreateDTO dto) {
        log.info("创建组织请求，orgCode: {}", dto.getOrgCode());
        OrganizationVO organization = organizationService.createOrganization(dto);
        return Result.success("创建成功", organization);
    }

    /**
     * 更新组织
     *
     * @param id  组织ID
     * @param dto 组织更新DTO
     * @return 更新后的组织信息
     */
    @PutMapping("/{id}")
    @RequirePermission("basics:org:update")
    @OperationLog(module = "组织管理", operation = "更新组织", logParams = true)
    public Result<OrganizationVO> updateOrganization(@PathVariable Long id, @Valid @RequestBody OrganizationUpdateDTO dto) {
        log.info("更新组织请求，id: {}", id);
        dto.setId(id);
        OrganizationVO organization = organizationService.updateOrganization(dto);
        return Result.success("更新成功", organization);
    }

    /**
     * 删除组织
     *
     * @param id 组织ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("basics:org:delete")
    @OperationLog(module = "组织管理", operation = "删除组织")
    public Result<Void> deleteOrganization(@PathVariable Long id) {
        log.info("删除组织请求，id: {}", id);
        organizationService.deleteOrganization(id);
        return Result.success("删除成功", null);
    }

    /**
     * 切换组织状态
     *
     * @param id     组织ID
     * @param status 状态
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @RequirePermission("basics:org:update")
    @OperationLog(module = "组织管理", operation = "切换组织状态")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("切换组织状态请求，id: {}, status: {}", id, status);
        organizationService.toggleStatus(id, status);
        return Result.success("操作成功", null);
    }
}
