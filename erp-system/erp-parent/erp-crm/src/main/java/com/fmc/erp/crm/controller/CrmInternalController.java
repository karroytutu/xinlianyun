package com.fmc.erp.crm.controller;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.crm.dto.CreditDeductDTO;
import com.fmc.erp.crm.dto.CreditReleaseDTO;
import com.fmc.erp.crm.service.ICustomerService;
import com.fmc.erp.crm.vo.CreditVO;
import com.fmc.erp.crm.vo.CustomerVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CRM服务内部接口控制器
 * <p>
 * 供其他微服务内部调用，不需要鉴权
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/crm/internal/v1/customers")
@RequiredArgsConstructor
public class CrmInternalController {

    private final ICustomerService customerService;

    /**
     * 根据ID查询客户信息
     *
     * @param id 客户ID
     * @return 客户信息
     */
    @GetMapping("/{id}")
    public Result<CustomerVO> getCustomerByIdInternal(@PathVariable Long id) {
        log.info("内部接口-查询客户请求，id: {}", id);
        CustomerVO customer = customerService.getCustomerByIdInternal(id);
        return Result.success("查询成功", customer);
    }

    /**
     * 批量查询客户信息
     *
     * @param ids 客户ID列表
     * @return 客户信息列表
     */
    @PostMapping("/batch")
    public Result<List<CustomerVO>> batchGetCustomers(@RequestBody List<Long> ids) {
        log.info("内部接口-批量查询客户请求，size: {}", ids != null ? ids.size() : 0);
        List<CustomerVO> customers = customerService.batchGetCustomers(ids);
        return Result.success("查询成功", customers);
    }

    /**
     * 查询客户信用额度
     *
     * @param id 客户ID
     * @return 信用额度信息
     */
    @GetMapping("/{id}/credit")
    public Result<CreditVO> getCustomerCredit(@PathVariable Long id) {
        log.info("内部接口-查询客户信用额度请求，id: {}", id);
        CreditVO credit = customerService.getCustomerCredit(id);
        return Result.success("查询成功", credit);
    }

    /**
     * 扣减信用额度
     * <p>
     * 订单创建时调用，占用客户信用额度
     * </p>
     *
     * @param id  客户ID
     * @param dto 扣减DTO
     * @return 操作结果
     */
    @PostMapping("/{id}/credit/deduct")
    public Result<Void> deductCredit(@PathVariable Long id, @Valid @RequestBody CreditDeductDTO dto) {
        log.info("内部接口-扣减信用额度请求，customerId: {}, amount: {}, orderNo: {}",
                id, dto.getAmount(), dto.getOrderNo());
        customerService.deductCredit(id, dto);
        return Result.success("扣减成功", null);
    }

    /**
     * 释放信用额度
     * <p>
     * 订单取消或收款时调用，释放占用的信用额度
     * </p>
     *
     * @param id  客户ID
     * @param dto 释放DTO
     * @return 操作结果
     */
    @PostMapping("/{id}/credit/release")
    public Result<Void> releaseCredit(@PathVariable Long id, @Valid @RequestBody CreditReleaseDTO dto) {
        log.info("内部接口-释放信用额度请求，customerId: {}, amount: {}, orderNo: {}",
                id, dto.getAmount(), dto.getOrderNo());
        customerService.releaseCredit(id, dto);
        return Result.success("释放成功", null);
    }
}
