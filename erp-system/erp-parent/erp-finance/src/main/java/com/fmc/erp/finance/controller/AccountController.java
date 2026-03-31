package com.fmc.erp.finance.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.finance.dto.AccountCreateDTO;
import com.fmc.erp.finance.dto.AccountQueryDTO;
import com.fmc.erp.finance.dto.AccountUpdateDTO;
import com.fmc.erp.finance.service.IAccountService;
import com.fmc.erp.finance.vo.AccountVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/finance/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final IAccountService accountService;

    @GetMapping
    public Result<PageResult<AccountVO>> pageAccounts(
            @RequestParam(required = false) Integer accountType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        AccountQueryDTO dto = new AccountQueryDTO();
        dto.setAccountType(accountType);
        dto.setStatus(status);
        dto.setKeyword(keyword);
        dto.setPage(page);
        dto.setSize(size);
        return Result.success(accountService.pageAccounts(dto));
    }

    @GetMapping("/enabled")
    public Result<List<AccountVO>> listEnabledAccounts() {
        return Result.success(accountService.listEnabledAccounts());
    }

    @GetMapping("/{id}")
    public Result<AccountVO> getAccountById(@PathVariable Long id) {
        return Result.success(accountService.getAccountById(id));
    }

    @PostMapping
    public Result<Long> createAccount(@Valid @RequestBody AccountCreateDTO dto) {
        Long id = accountService.createAccount(dto);
        return Result.success("创建成功", id);
    }

    @PutMapping("/{id}")
    public Result<Void> updateAccount(@PathVariable Long id, @Valid @RequestBody AccountUpdateDTO dto) {
        dto.setId(id);
        accountService.updateAccount(dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/{id}/enable")
    public Result<Void> enableAccount(@PathVariable Long id) {
        accountService.enableAccount(id);
        return Result.success("启用成功", null);
    }

    @PostMapping("/{id}/disable")
    public Result<Void> disableAccount(@PathVariable Long id) {
        accountService.disableAccount(id);
        return Result.success("禁用成功", null);
    }

    @PostMapping("/{id}/default")
    public Result<Void> setDefaultAccount(@PathVariable Long id) {
        accountService.setDefaultAccount(id);
        return Result.success("设置成功", null);
    }
}
