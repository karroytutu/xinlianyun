package com.fmc.erp.report.service.impl;

import com.fmc.erp.report.dto.SupplierQueryDTO;
import com.fmc.erp.report.service.ISupplierReportService;
import com.fmc.erp.report.vo.SupplierAnalysisVO;
import com.fmc.erp.report.vo.SupplierDeliveryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * 供应商报表服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierReportServiceImpl implements ISupplierReportService {

    @Override
    public SupplierAnalysisVO getAnalysis(SupplierQueryDTO query) {
        SupplierAnalysisVO vo = new SupplierAnalysisVO();

        // 汇总数据
        SupplierAnalysisVO.AnalysisSummaryVO summary = new SupplierAnalysisVO.AnalysisSummaryVO();
        summary.setTotalSuppliers(0);
        summary.setActiveSuppliers(0);
        summary.setNewSuppliers(0);
        vo.setSummary(summary);

        vo.setRecords(new ArrayList<>());

        return vo;
    }

    @Override
    public SupplierDeliveryVO getDeliveryAnalysis(SupplierQueryDTO query) {
        SupplierDeliveryVO vo = new SupplierDeliveryVO();

        // 汇总数据
        SupplierDeliveryVO.DeliverySummaryVO summary = new SupplierDeliveryVO.DeliverySummaryVO();
        summary.setTotalOrders(0);
        summary.setOnTimeOrders(0);
        summary.setDelayedOrders(0);
        summary.setOnTimeRate(BigDecimal.ZERO);
        vo.setSummary(summary);

        vo.setBySupplier(new ArrayList<>());

        return vo;
    }
}
