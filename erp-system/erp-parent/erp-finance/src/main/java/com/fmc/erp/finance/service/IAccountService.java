package com.fmc.erp.finance.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.finance.dto.AccountCreateDTO;
import com.fmc.erp.finance.dto.AccountQueryDTO;
import com.fmc.erp.finance.dto.AccountUpdateDTO;
import com.fmc.erp.finance.vo.AccountVO;

import java.util.List;

/**
 * 账户服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IAccountService {

    /**
     * 分页查询账户列表
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<AccountVO> pageAccounts(AccountQueryDTO dto);

    /**
     * 查询所有启用的账户
     *
     * @return 账户列表
     */
    List<AccountVO> listEnabledAccounts();

    /**
     * 根据ID查询账户详情
     *
     * @param id 账户ID
     * @return 账户VO
     */
    AccountVO getAccountById(Long id);

    /**
     * 创建账户
     *
     * @param dto 创建DTO
     * @return 账户ID
     */
    Long createAccount(AccountCreateDTO dto);

    /**
     * 更新账户
     *
     * @param dto 更新DTO
     */
    void updateAccount(AccountUpdateDTO dto);

    /**
     * 删除账户
     *
     * @param id 账户ID
     */
    void deleteAccount(Long id);

    /**
     * 启用账户
     *
     * @param id 账户ID
     */
    void enableAccount(Long id);

    /**
     * 禁用账户
     *
     * @param id 账户ID
     */
    void disableAccount(Long id);

    /**
     * 设置默认账户
     *
     * @param id 账户ID
     */
    void setDefaultAccount(Long id);
}
