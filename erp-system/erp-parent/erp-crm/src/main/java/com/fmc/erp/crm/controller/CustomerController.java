package com.fmc.erp.crm.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.crm.dto.*;
import com.fmc.erp.crm.service.ICustomerService;
import com.fmc.erp.crm.vo.CustomerDetailVO;
import com.fmc.erp.crm.vo.CustomerOptionVO;
import com.fmc.erp.crm.vo.CustomerVO;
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
 * 客户控制器
 * <p>
 * 提供客户管理相关API接口
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/crm/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final ICustomerService customerService;

    /**
     * 分页查询客户列表
     *
     * @param queryDTO 查询条件
     * @return 客户分页列表
     */
    @GetMapping
    @RequirePermission("crm:customer:list")
    public Result<PageResult<CustomerVO>> pageCustomers(CustomerQueryDTO queryDTO) {
        log.info("分页查询客户列表请求，page: {}, size: {}, customerName: {}",
                queryDTO.getPage(), queryDTO.getSize(), queryDTO.getCustomerName());
        PageResult<CustomerVO> pageResult = customerService.pageCustomers(queryDTO);
        return Result.success("查询成功", pageResult);
    }

    /**
     * 根据ID查询客户详情
     *
     * @param id 客户ID
     * @return 客户详情
     */
    @GetMapping("/{id}")
    @RequirePermission("crm:customer:query")
    public Result<CustomerDetailVO> getCustomerById(@PathVariable Long id) {
        log.info("查询客户详情请求，id: {}", id);
        CustomerDetailVO customer = customerService.getCustomerById(id);
        return Result.success("查询成功", customer);
    }

    /**
     * 创建客户
     *
     * @param dto 客户创建DTO
     * @return 创建后的客户信息
     */
    @PostMapping
    @RequirePermission("crm:customer:create")
    @OperationLog(module = "客户管理", operation = "创建客户", logParams = true)
    public Result<CustomerVO> createCustomer(@Valid @RequestBody CustomerCreateDTO dto) {
        log.info("创建客户请求，customerCode: {}, customerName: {}", dto.getCustomerCode(), dto.getCustomerName());
        CustomerVO customer = customerService.createCustomer(dto);
        return Result.success("创建成功", customer);
    }

    /**
     * 更新客户
     *
     * @param id  客户ID
     * @param dto 客户更新DTO
     * @return 更新后的客户信息
     */
    @PutMapping("/{id}")
    @RequirePermission("crm:customer:update")
    @OperationLog(module = "客户管理", operation = "更新客户", logParams = true)
    public Result<CustomerVO> updateCustomer(@PathVariable Long id, @Valid @RequestBody CustomerUpdateDTO dto) {
        log.info("更新客户请求，id: {}, customerName: {}", id, dto.getCustomerName());
        dto.setId(id);
        CustomerVO customer = customerService.updateCustomer(dto);
        return Result.success("更新成功", customer);
    }

    /**
     * 删除客户
     *
     * @param id 客户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("crm:customer:delete")
    @OperationLog(module = "客户管理", operation = "删除客户")
    public Result<Void> deleteCustomer(@PathVariable Long id) {
        log.info("删除客户请求，id: {}", id);
        customerService.deleteCustomer(id);
        return Result.success("删除成功", null);
    }

    /**
     * 变更客户状态
     *
     * @param id  客户ID
     * @param dto 状态变更DTO
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @RequirePermission("crm:customer:update")
    @OperationLog(module = "客户管理", operation = "变更客户状态")
    public Result<Void> changeCustomerStatus(@PathVariable Long id, @Valid @RequestBody StatusChangeDTO dto) {
        log.info("变更客户状态请求，id: {}, status: {}", id, dto.getStatus());
        customerService.changeCustomerStatus(id, dto);
        return Result.success("操作成功", null);
    }

    /**
     * 获取客户下拉选项列表
     *
     * @param queryDTO 查询条件
     * @return 客户选项列表
     */
    @GetMapping("/options")
    public Result<List<CustomerOptionVO>> getCustomerOptions(CustomerQueryDTO queryDTO) {
        log.info("获取客户下拉选项请求，customerName: {}", queryDTO.getCustomerName());
        List<CustomerOptionVO> options = customerService.getCustomerOptions(queryDTO);
        return Result.success("查询成功", options);
    }
}
