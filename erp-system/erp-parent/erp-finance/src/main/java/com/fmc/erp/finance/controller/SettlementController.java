package com.fmc.erp.finance.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.finance.dto.SettlementQueryDTO;
import com.fmc.erp.finance.service.ISettlementService;
import com.fmc.erp.finance.vo.SettlementLogVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/finance/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final ISettlementService settlementService;

    @GetMapping("/logs")
    public Result<PageResult<SettlementLogVO>> pageSettlementLogs(
            @RequestParam(required = false) Long receivableId,
            @RequestParam(required = false) Long payableId,
            @RequestParam(required = false) Long receiptId,
            @RequestParam(required = false) Long paymentId,
            @RequestParam(required = false) Integer settlementType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        SettlementQueryDTO dto = new SettlementQueryDTO();
        dto.setReceivableId(receivableId);
        dto.setPayableId(payableId);
        dto.setReceiptId(receiptId);
        dto.setPaymentId(paymentId);
        dto.setSettlementType(settlementType);
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);
        dto.setPage(page);
        dto.setSize(size);
        return Result.success(settlementService.pageSettlementLogs(dto));
    }

    @GetMapping("/logs/by-receivable/{receivableId}")
    public Result<List<SettlementLogVO>> getSettlementLogsByReceivableId(@PathVariable Long receivableId) {
        return Result.success(settlementService.getSettlementLogsByReceivableId(receivableId));
    }

    @GetMapping("/logs/by-payable/{payableId}")
    public Result<List<SettlementLogVO>> getSettlementLogsByPayableId(@PathVariable Long payableId) {
        return Result.success(settlementService.getSettlementLogsByPayableId(payableId));
    }

    @GetMapping("/logs/by-receipt/{receiptId}")
    public Result<List<SettlementLogVO>> getSettlementLogsByReceiptId(@PathVariable Long receiptId) {
        return Result.success(settlementService.getSettlementLogsByReceiptId(receiptId));
    }

    @GetMapping("/logs/by-payment/{paymentId}")
    public Result<List<SettlementLogVO>> getSettlementLogsByPaymentId(@PathVariable Long paymentId) {
        return Result.success(settlementService.getSettlementLogsByPaymentId(paymentId));
    }
}
