package com.fmc.erp.report.service.impl;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.report.dto.PurchaseQueryDTO;
import com.fmc.erp.report.service.IPurchaseReportService;
import com.fmc.erp.report.vo.PurchaseStatisticsVO;
import com.fmc.erp.report.vo.SupplierPurchaseSummaryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * 采购报表服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseReportServiceImpl implements IPurchaseReportService {

    @Override
    public PurchaseStatisticsVO getStatistics(PurchaseQueryDTO query) {
        PurchaseStatisticsVO vo = new PurchaseStatisticsVO();

        PurchaseStatisticsVO.PeriodVO period = new PurchaseStatisticsVO.PeriodVO();
        period.setStartDate(query.getStartDate());
        period.setEndDate(query.getEndDate());
        vo.setPeriod(period);

        // 汇总数据
        PurchaseStatisticsVO.PurchaseSummaryVO summary = new PurchaseStatisticsVO.PurchaseSummaryVO();
        summary.setTotalOrders(0);
        summary.setTotalAmount(BigDecimal.ZERO);
        summary.setTotalQuantity(BigDecimal.ZERO);
        summary.setAvgOrderAmount(BigDecimal.ZERO);
        vo.setSummary(summary);

        vo.setBySupplier(new ArrayList<>());
        vo.setByCategory(new ArrayList<>());
        vo.setTrend(new ArrayList<>());

        return vo;
    }

    @Override
    public PageResult<SupplierPurchaseSummaryVO> getSupplierSummary(PurchaseQueryDTO query) {
        return PageResult.empty();
    }
}
