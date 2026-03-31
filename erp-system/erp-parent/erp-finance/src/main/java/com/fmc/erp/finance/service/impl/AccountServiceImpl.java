package com.fmc.erp.finance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.finance.dto.AccountCreateDTO;
import com.fmc.erp.finance.dto.AccountQueryDTO;
import com.fmc.erp.finance.dto.AccountUpdateDTO;
import com.fmc.erp.finance.entity.Account;
import com.fmc.erp.finance.enums.AccountTypeEnum;
import com.fmc.erp.finance.mapper.AccountMapper;
import com.fmc.erp.finance.service.IAccountService;
import com.fmc.erp.finance.vo.AccountVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 账户服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements IAccountService {

    private final AccountMapper accountMapper;

    @Override
    public PageResult<AccountVO> pageAccounts(AccountQueryDTO dto) {
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : 1;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : 10;
        Page<Account> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Account> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Account::getIsDeleted, 0);

        if (dto.getAccountType() != null) {
            wrapper.eq(Account::getAccountType, dto.getAccountType());
        }

        if (dto.getStatus() != null) {
            wrapper.eq(Account::getStatus, dto.getStatus());
        }

        if (StrUtil.isNotBlank(dto.getKeyword())) {
            wrapper.and(w -> w.like(Account::getAccountCode, dto.getKeyword())
                    .or()
                    .like(Account::getAccountName, dto.getKeyword()));
        }

        wrapper.orderByDesc(Account::getCreatedAt);

        IPage<Account> entityPage = accountMapper.selectPage(page, wrapper);
        List<AccountVO> voList = entityPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, entityPage.getTotal(), entityPage.getSize(), entityPage.getCurrent());
    }

    @Override
    public List<AccountVO> listEnabledAccounts() {
        LambdaQueryWrapper<Account> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Account::getIsDeleted, 0)
                .eq(Account::getStatus, 1)
                .orderByDesc(Account::getIsDefault)
                .orderByDesc(Account::getCreatedAt);

        List<Account> accounts = accountMapper.selectList(wrapper);
        return accounts.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public AccountVO getAccountById(Long id) {
        Account account = accountMapper.selectById(id);
        if (account == null || account.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "账户不存在");
        }
        return convertToVO(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAccount(AccountCreateDTO dto) {
        log.info("创建账户: accountCode={}", dto.getAccountCode());

        // 校验账户编码唯一性
        checkAccountCodeUnique(dto.getAccountCode(), null);

        Account account = new Account();
        BeanUtil.copyProperties(dto, account);
        account.setStatus(1);
        account.setIsDefault(0);
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        if (StrUtil.isBlank(account.getCurrency())) {
            account.setCurrency("CNY");
        }
        account.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        account.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        accountMapper.insert(account);

        log.info("创建账户成功: accountId={}", account.getId());
        return account.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAccount(AccountUpdateDTO dto) {
        log.info("更新账户: accountId={}", dto.getId());

        Account account = accountMapper.selectById(dto.getId());
        if (account == null || account.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "账户不存在");
        }

        BeanUtil.copyProperties(dto, account);
        account.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        accountMapper.updateById(account);

        log.info("更新账户成功: accountId={}", dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAccount(Long id) {
        log.info("删除账户: accountId={}", id);

        Account account = accountMapper.selectById(id);
        if (account == null || account.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "账户不存在");
        }

        account.setIsDeleted(1);
        account.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        accountMapper.updateById(account);

        log.info("删除账户成功: accountId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableAccount(Long id) {
        log.info("启用账户: accountId={}", id);

        Account account = accountMapper.selectById(id);
        if (account == null || account.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "账户不存在");
        }

        account.setStatus(1);
        account.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        accountMapper.updateById(account);

        log.info("启用账户成功: accountId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableAccount(Long id) {
        log.info("禁用账户: accountId={}", id);

        Account account = accountMapper.selectById(id);
        if (account == null || account.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "账户不存在");
        }

        account.setStatus(0);
        account.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        accountMapper.updateById(account);

        log.info("禁用账户成功: accountId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAccount(Long id) {
        log.info("设置默认账户: accountId={}", id);

        Account account = accountMapper.selectById(id);
        if (account == null || account.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "账户不存在");
        }

        // 先将同类型的账户都设为非默认
        LambdaQueryWrapper<Account> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Account::getAccountType, account.getAccountType())
                .eq(Account::getIsDeleted, 0);
        List<Account> accounts = accountMapper.selectList(wrapper);
        for (Account acc : accounts) {
            acc.setIsDefault(0);
            acc.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
            accountMapper.updateById(acc);
        }

        // 设置当前账户为默认
        account.setIsDefault(1);
        account.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        accountMapper.updateById(account);

        log.info("设置默认账户成功: accountId={}", id);
    }

    private void checkAccountCodeUnique(String accountCode, Long excludeId) {
        LambdaQueryWrapper<Account> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Account::getAccountCode, accountCode)
                .eq(Account::getIsDeleted, 0);
        if (excludeId != null) {
            wrapper.ne(Account::getId, excludeId);
        }
        Long count = accountMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BizException(ResultCodeEnum.ALREADY_EXISTS, "账户编码已存在");
        }
    }

    private AccountVO convertToVO(Account account) {
        AccountVO vo = new AccountVO();
        BeanUtil.copyProperties(account, vo);
        vo.setId(String.valueOf(account.getId()));

        // 设置枚举名称
        for (AccountTypeEnum typeEnum : AccountTypeEnum.values()) {
            if (typeEnum.getCode() == account.getAccountType()) {
                vo.setAccountTypeName(typeEnum.getDesc());
                break;
            }
        }

        vo.setStatusName(account.getStatus() == 1 ? "启用" : "禁用");

        return vo;
    }
}
