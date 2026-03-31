package com.fmc.erp.crm.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.crm.dto.*;
import com.fmc.erp.crm.vo.*;

import java.util.List;

/**
 * 客户服务接口
 * <p>
 * 提供客户管理相关业务操作
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface ICustomerService {

    /**
     * 分页查询客户列表
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    PageResult<CustomerVO> pageCustomers(CustomerQueryDTO dto);

    /**
     * 根据ID查询客户详情
     *
     * @param id 客户ID
     * @return 客户详情
     */
    CustomerDetailVO getCustomerById(Long id);

    /**
     * 创建客户
     *
     * @param dto 创建DTO
     * @return 创建后的客户信息
     */
    CustomerVO createCustomer(CustomerCreateDTO dto);

    /**
     * 更新客户
     *
     * @param dto 更新DTO
     * @return 更新后的客户信息
     */
    CustomerVO updateCustomer(CustomerUpdateDTO dto);

    /**
     * 删除客户（软删除）
     *
     * @param id 客户ID
     */
    void deleteCustomer(Long id);

    /**
     * 变更客户状态
     *
     * @param id  客户ID
     * @param dto 状态变更DTO
     */
    void changeCustomerStatus(Long id, StatusChangeDTO dto);

    /**
     * 获取客户下拉选项列表
     *
     * @param dto 查询条件
     * @return 客户选项列表
     */
    List<CustomerOptionVO> getCustomerOptions(CustomerQueryDTO dto);

    /**
     * 查询客户信用额度
     *
     * @param id 客户ID
     * @return 信用额度信息
     */
    CreditVO getCustomerCredit(Long id);

    /**
     * 扣减信用额度
     * <p>
     * 订单创建时调用，占用客户信用额度
     * </p>
     *
     * @param id  客户ID
     * @param dto 扣减DTO
     */
    void deductCredit(Long id, CreditDeductDTO dto);

    /**
     * 释放信用额度
     * <p>
     * 订单取消或收款时调用，释放占用的信用额度
     * </p>
     *
     * @param id  客户ID
     * @param dto 释放DTO
     */
    void releaseCredit(Long id, CreditReleaseDTO dto);

    /**
     * 根据ID查询客户信息（内部接口）
     * <p>
     * 供其他服务通过Feign调用
     * </p>
     *
     * @param id 客户ID
     * @return 客户信息
     */
    CustomerVO getCustomerByIdInternal(Long id);

    /**
     * 批量查询客户信息
     *
     * @param ids 客户ID列表
     * @return 客户信息列表
     */
    List<CustomerVO> batchGetCustomers(List<Long> ids);
}
