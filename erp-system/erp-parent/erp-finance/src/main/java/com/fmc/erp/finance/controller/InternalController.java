package com.fmc.erp.finance.controller;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.finance.dto.PayableCreateDTO;
import com.fmc.erp.finance.dto.PayableOffsetDTO;
import com.fmc.erp.finance.dto.ReceivableCreateDTO;
import com.fmc.erp.finance.dto.ReceivableOffsetDTO;
import com.fmc.erp.finance.dto.VoucherCreateDTO;
import com.fmc.erp.finance.service.IPayableService;
import com.fmc.erp.finance.service.IReceivableService;
import com.fmc.erp.finance.service.IVoucherService;
import com.fmc.erp.finance.vo.PayableSummaryVO;
import com.fmc.erp.finance.vo.PayableVO;
import com.fmc.erp.finance.vo.ReceivableSummaryVO;
import com.fmc.erp.finance.vo.ReceivableVO;
import com.fmc.erp.finance.vo.VoucherVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/finance/internal")
@RequiredArgsConstructor
public class InternalController {

    private final IReceivableService receivableService;
    private final IPayableService payableService;
    private final IVoucherService voucherService;

    @GetMapping("/receivables/{id}")
    public Result<ReceivableVO> getReceivable(@PathVariable Long id) {
        return Result.success(receivableService.getReceivableById(id));
    }

    @PostMapping("/receivables")
    public Result<ReceivableVO> createReceivable(@Valid @RequestBody ReceivableCreateDTO dto) {
        ReceivableVO vo = receivableService.createReceivable(dto);
        return Result.success("创建成功", vo);
    }

    @PostMapping("/receivables/batch")
    public Result<List<ReceivableVO>> batchCreateReceivables(@Valid @RequestBody List<ReceivableCreateDTO> dtoList) {
        List<ReceivableVO> voList = receivableService.batchCreateReceivables(dtoList);
        return Result.success("创建成功", voList);
    }

    @PutMapping("/receivables/{id}/offset")
    public Result<Void> offsetReceivable(@PathVariable Long id, @Valid @RequestBody ReceivableOffsetDTO dto) {
        receivableService.offsetReceivable(id, dto);
        return Result.success("冲抵成功", null);
    }

    @GetMapping("/customers/{customerId}/receivable-summary")
    public Result<ReceivableSummaryVO> getCustomerReceivableSummary(@PathVariable Long customerId) {
        return Result.success(receivableService.getCustomerReceivableSummary(customerId));
    }

    @GetMapping("/payables/{id}")
    public Result<PayableVO> getPayable(@PathVariable Long id) {
        return Result.success(payableService.getPayableById(id));
    }

    @PostMapping("/payables")
    public Result<PayableVO> createPayable(@Valid @RequestBody PayableCreateDTO dto) {
        PayableVO vo = payableService.createPayable(dto);
        return Result.success("创建成功", vo);
    }

    @PutMapping("/payables/{id}/offset")
    public Result<Void> offsetPayable(@PathVariable Long id, @Valid @RequestBody PayableOffsetDTO dto) {
        payableService.offsetPayable(id, dto);
        return Result.success("冲抵成功", null);
    }

    @GetMapping("/suppliers/{supplierId}/payable-summary")
    public Result<PayableSummaryVO> getSupplierPayableSummary(@PathVariable Long supplierId) {
        return Result.success(payableService.getSupplierPayableSummary(supplierId));
    }

    @PostMapping("/vouchers")
    public Result<VoucherVO> createVoucher(@Valid @RequestBody VoucherCreateDTO dto) {
        VoucherVO vo = voucherService.createVoucher(dto);
        return Result.success("创建成功", vo);
    }
}
