package com.fmc.erp.basics.controller;

import com.fmc.erp.basics.dto.SupplierCreateDTO;
import com.fmc.erp.basics.dto.SupplierQueryDTO;
import com.fmc.erp.basics.dto.SupplierUpdateDTO;
import com.fmc.erp.basics.service.ISupplierService;
import com.fmc.erp.basics.vo.SupplierVO;
import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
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

/**
 * 供应商控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/basics/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final ISupplierService supplierService;

    /**
     * 分页查询供应商列表
     *
     * @param queryDTO 查询条件
     * @return 供应商分页列表
     */
    @GetMapping
    @RequirePermission("basics:supplier:list")
    public Result<PageResult<SupplierVO>> pageSuppliers(SupplierQueryDTO queryDTO) {
        log.info("分页查询供应商列表请求，page: {}, size: {}", queryDTO.getPage(), queryDTO.getSize());
        PageResult<SupplierVO> pageResult = supplierService.pageSuppliers(queryDTO);
        return Result.success("查询成功", pageResult);
    }

    /**
     * 根据ID查询供应商
     *
     * @param id 供应商ID
     * @return 供应商详情
     */
    @GetMapping("/{id}")
    @RequirePermission("basics:supplier:query")
    public Result<SupplierVO> getSupplierById(@PathVariable Long id) {
        log.info("查询供应商详情请求，id: {}", id);
        SupplierVO supplier = supplierService.getSupplierById(id);
        return Result.success("查询成功", supplier);
    }

    /**
     * 创建供应商
     *
     * @param dto 供应商创建DTO
     * @return 创建后的供应商信息
     */
    @PostMapping
    @RequirePermission("basics:supplier:create")
    @OperationLog(module = "供应商管理", operation = "创建供应商", logParams = true)
    public Result<SupplierVO> createSupplier(@Valid @RequestBody SupplierCreateDTO dto) {
        log.info("创建供应商请求，supplierCode: {}", dto.getSupplierCode());
        SupplierVO supplier = supplierService.createSupplier(dto);
        return Result.success("创建成功", supplier);
    }

    /**
     * 更新供应商
     *
     * @param id  供应商ID
     * @param dto 供应商更新DTO
     * @return 更新后的供应商信息
     */
    @PutMapping("/{id}")
    @RequirePermission("basics:supplier:update")
    @OperationLog(module = "供应商管理", operation = "更新供应商", logParams = true)
    public Result<SupplierVO> updateSupplier(@PathVariable Long id, @Valid @RequestBody SupplierUpdateDTO dto) {
        log.info("更新供应商请求，id: {}", id);
        dto.setId(id);
        SupplierVO supplier = supplierService.updateSupplier(dto);
        return Result.success("更新成功", supplier);
    }

    /**
     * 删除供应商
     *
     * @param id 供应商ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("basics:supplier:delete")
    @OperationLog(module = "供应商管理", operation = "删除供应商")
    public Result<Void> deleteSupplier(@PathVariable Long id) {
        log.info("删除供应商请求，id: {}", id);
        supplierService.deleteSupplier(id);
        return Result.success("删除成功", null);
    }

    /**
     * 切换供应商状态
     *
     * @param id     供应商ID
     * @param status 状态
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @RequirePermission("basics:supplier:update")
    @OperationLog(module = "供应商管理", operation = "切换供应商状态")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("切换供应商状态请求，id: {}, status: {}", id, status);
        supplierService.toggleStatus(id, status);
        return Result.success("操作成功", null);
    }
}
