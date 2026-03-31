package com.fmc.erp.finance.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.finance.dto.VoucherCreateDTO;
import com.fmc.erp.finance.dto.VoucherQueryDTO;
import com.fmc.erp.finance.service.IVoucherService;
import com.fmc.erp.finance.vo.VoucherDetailVO;
import com.fmc.erp.finance.vo.VoucherVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/finance/vouchers")
@RequiredArgsConstructor
public class VoucherController {

    private final IVoucherService voucherService;

    @GetMapping
    public Result<PageResult<VoucherVO>> pageVouchers(
            @RequestParam(required = false) Integer voucherType,
            @RequestParam(required = false) String accountingPeriod,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        VoucherQueryDTO dto = new VoucherQueryDTO();
        dto.setVoucherType(voucherType);
        dto.setAccountingPeriod(accountingPeriod);
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);
        dto.setStatus(status);
        dto.setPage(page);
        dto.setSize(size);
        return Result.success(voucherService.pageVouchers(dto));
    }

    @GetMapping("/{id}")
    public Result<VoucherDetailVO> getVoucherById(@PathVariable Long id) {
        return Result.success(voucherService.getVoucherById(id));
    }

    @GetMapping("/by-source")
    public Result<VoucherVO> getVoucherBySource(
            @RequestParam String sourceType,
            @RequestParam Long sourceId) {
        return Result.success(voucherService.getVoucherBySource(sourceType, sourceId));
    }

    @PostMapping
    public Result<VoucherVO> createVoucher(@Valid @RequestBody VoucherCreateDTO dto) {
        VoucherVO vo = voucherService.createVoucher(dto);
        return Result.success("创建成功", vo);
    }

    @PostMapping("/{id}/approve")
    public Result<Void> approveVoucher(@PathVariable Long id) {
        voucherService.approveVoucher(id);
        return Result.success("审核成功", null);
    }

    @PostMapping("/{id}/post")
    public Result<Void> postVoucher(@PathVariable Long id) {
        voucherService.postVoucher(id);
        return Result.success("过账成功", null);
    }

    @PostMapping("/{id}/void")
    public Result<Void> voidVoucher(@PathVariable Long id, @RequestParam(required = false) String reason) {
        voucherService.voidVoucher(id, reason);
        return Result.success("作废成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteVoucher(@PathVariable Long id) {
        voucherService.deleteVoucher(id);
        return Result.success("删除成功", null);
    }
}
