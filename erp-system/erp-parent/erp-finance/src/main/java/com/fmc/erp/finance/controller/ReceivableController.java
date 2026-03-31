package com.fmc.erp.finance.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.finance.dto.ReceivableAdjustDTO;
import com.fmc.erp.finance.dto.ReceivableQueryDTO;
import com.fmc.erp.finance.service.IReceivableService;
import com.fmc.erp.finance.vo.ReceivableStatisticsVO;
import com.fmc.erp.finance.vo.ReceivableSummaryVO;
import com.fmc.erp.finance.vo.ReceivableVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/finance/receivables")
@RequiredArgsConstructor
public class ReceivableController {

    private final IReceivableService receivableService;

    @GetMapping
    public Result<PageResult<ReceivableVO>> pageReceivables(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer overdueStatus,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        ReceivableQueryDTO dto = new ReceivableQueryDTO();
        dto.setCustomerId(customerId);
        dto.setStatus(status);
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);
        dto.setKeyword(keyword);
        dto.setOverdueStatus(overdueStatus);
        dto.setPage(page);
        dto.setSize(size);
        return Result.success(receivableService.pageReceivables(dto));
    }

    @GetMapping("/{id}")
    public Result<ReceivableVO> getReceivableById(@PathVariable Long id) {
        return Result.success(receivableService.getReceivableById(id));
    }

    @GetMapping("/overdue")
    public Result<PageResult<ReceivableVO>> getOverdueReceivables(
            @RequestParam(required = false) Integer overdueDays,
            @RequestParam(required = false) Long customerId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(receivableService.getOverdueReceivables(page, size, overdueDays, customerId));
    }

    @GetMapping("/statistics")
    public Result<ReceivableStatisticsVO> getReceivableStatistics(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(receivableService.getReceivableStatistics(customerId, startDate, endDate));
    }

    @PostMapping("/{id}/adjust")
    public Result<Void> adjustReceivable(@PathVariable Long id, @Valid @RequestBody ReceivableAdjustDTO dto) {
        receivableService.adjustReceivable(id, dto);
        return Result.success("调整成功", null);
    }

    @GetMapping("/customers/{customerId}/summary")
    public Result<ReceivableSummaryVO> getCustomerReceivableSummary(@PathVariable Long customerId) {
        return Result.success(receivableService.getCustomerReceivableSummary(customerId));
    }
}
