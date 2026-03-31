package com.fmc.erp.finance.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.finance.dto.PayableAdjustDTO;
import com.fmc.erp.finance.dto.PayableQueryDTO;
import com.fmc.erp.finance.service.IPayableService;
import com.fmc.erp.finance.vo.PayableStatisticsVO;
import com.fmc.erp.finance.vo.PayableSummaryVO;
import com.fmc.erp.finance.vo.PayableVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/finance/payables")
@RequiredArgsConstructor
public class PayableController {

    private final IPayableService payableService;

    @GetMapping
    public Result<PageResult<PayableVO>> pagePayables(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PayableQueryDTO dto = new PayableQueryDTO();
        dto.setSupplierId(supplierId);
        dto.setStatus(status);
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);
        dto.setKeyword(keyword);
        dto.setPage(page);
        dto.setSize(size);
        return Result.success(payableService.pagePayables(dto));
    }

    @GetMapping("/{id}")
    public Result<PayableVO> getPayableById(@PathVariable Long id) {
        return Result.success(payableService.getPayableById(id));
    }

    @GetMapping("/statistics")
    public Result<PayableStatisticsVO> getPayableStatistics(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(payableService.getPayableStatistics(supplierId, startDate, endDate));
    }

    @PostMapping("/{id}/adjust")
    public Result<Void> adjustPayable(@PathVariable Long id, @Valid @RequestBody PayableAdjustDTO dto) {
        payableService.adjustPayable(id, dto);
        return Result.success("调整成功", null);
    }

    @GetMapping("/suppliers/{supplierId}/summary")
    public Result<PayableSummaryVO> getSupplierPayableSummary(@PathVariable Long supplierId) {
        return Result.success(payableService.getSupplierPayableSummary(supplierId));
    }
}
