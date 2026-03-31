package com.fmc.erp.finance.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.finance.dto.ReceiptCreateDTO;
import com.fmc.erp.finance.dto.ReceiptQueryDTO;
import com.fmc.erp.finance.dto.ReceiptSettleDTO;
import com.fmc.erp.finance.service.IReceiptService;
import com.fmc.erp.finance.vo.ReceiptVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/finance/receipts")
@RequiredArgsConstructor
public class ReceiptController {

    private final IReceiptService receiptService;

    @GetMapping
    public Result<PageResult<ReceiptVO>> pageReceipts(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        ReceiptQueryDTO dto = new ReceiptQueryDTO();
        dto.setCustomerId(customerId);
        dto.setStatus(status);
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);
        dto.setKeyword(keyword);
        dto.setPage(page);
        dto.setSize(size);
        return Result.success(receiptService.pageReceipts(dto));
    }

    @GetMapping("/{id}")
    public Result<ReceiptVO> getReceiptById(@PathVariable Long id) {
        return Result.success(receiptService.getReceiptById(id));
    }

    @PostMapping
    public Result<ReceiptVO> createReceipt(@Valid @RequestBody ReceiptCreateDTO dto) {
        ReceiptVO vo = receiptService.createReceipt(dto);
        return Result.success("创建成功", vo);
    }

    @PutMapping("/{id}")
    public Result<Void> updateReceipt(@PathVariable Long id, @Valid @RequestBody ReceiptCreateDTO dto) {
        receiptService.updateReceipt(id, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteReceipt(@PathVariable Long id) {
        receiptService.deleteReceipt(id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/{id}/approve")
    public Result<Void> approveReceipt(@PathVariable Long id) {
        receiptService.approveReceipt(id);
        return Result.success("审核通过", null);
    }

    @PostMapping("/{id}/reject")
    public Result<Void> rejectReceipt(@PathVariable Long id) {
        receiptService.rejectReceipt(id);
        return Result.success("审核驳回", null);
    }

    @PostMapping("/{id}/settle")
    public Result<Void> settleReceivables(@PathVariable Long id, @Valid @RequestBody ReceiptSettleDTO dto) {
        receiptService.settleReceivables(id, dto);
        return Result.success("核销成功", null);
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancelReceipt(@PathVariable Long id) {
        receiptService.cancelReceipt(id);
        return Result.success("取消成功", null);
    }
}
