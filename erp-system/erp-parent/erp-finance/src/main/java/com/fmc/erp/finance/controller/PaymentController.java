package com.fmc.erp.finance.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.finance.dto.PaymentCreateDTO;
import com.fmc.erp.finance.dto.PaymentPayDTO;
import com.fmc.erp.finance.dto.PaymentQueryDTO;
import com.fmc.erp.finance.dto.PaymentSettleDTO;
import com.fmc.erp.finance.service.IPaymentService;
import com.fmc.erp.finance.vo.PaymentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/finance/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final IPaymentService paymentService;

    @GetMapping
    public Result<PageResult<PaymentVO>> pagePayments(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PaymentQueryDTO dto = new PaymentQueryDTO();
        dto.setSupplierId(supplierId);
        dto.setStatus(status);
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);
        dto.setKeyword(keyword);
        dto.setPage(page);
        dto.setSize(size);
        return Result.success(paymentService.pagePayments(dto));
    }

    @GetMapping("/{id}")
    public Result<PaymentVO> getPaymentById(@PathVariable Long id) {
        return Result.success(paymentService.getPaymentById(id));
    }

    @PostMapping
    public Result<PaymentVO> createPayment(@Valid @RequestBody PaymentCreateDTO dto) {
        PaymentVO vo = paymentService.createPayment(dto);
        return Result.success("创建成功", vo);
    }

    @PutMapping("/{id}")
    public Result<Void> updatePayment(@PathVariable Long id, @Valid @RequestBody PaymentCreateDTO dto) {
        paymentService.updatePayment(id, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/{id}/submit")
    public Result<Void> submitPayment(@PathVariable Long id) {
        paymentService.submitPayment(id);
        return Result.success("提交成功", null);
    }

    @PostMapping("/{id}/approve")
    public Result<Void> approvePayment(@PathVariable Long id) {
        paymentService.approvePayment(id);
        return Result.success("审批通过", null);
    }

    @PostMapping("/{id}/reject")
    public Result<Void> rejectPayment(@PathVariable Long id) {
        paymentService.rejectPayment(id);
        return Result.success("审批驳回", null);
    }

    @PostMapping("/{id}/pay")
    public Result<Void> payPayment(@PathVariable Long id, @Valid @RequestBody PaymentPayDTO dto) {
        paymentService.payPayment(id, dto);
        return Result.success("付款成功", null);
    }

    @PostMapping("/{id}/settle")
    public Result<Void> settlePayables(@PathVariable Long id, @Valid @RequestBody PaymentSettleDTO dto) {
        paymentService.settlePayables(id, dto);
        return Result.success("核销成功", null);
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancelPayment(@PathVariable Long id) {
        paymentService.cancelPayment(id);
        return Result.success("取消成功", null);
    }
}
