package com.fmc.erp.report.service.impl;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.report.dto.CustomerQueryDTO;
import com.fmc.erp.report.service.ICustomerReportService;
import com.fmc.erp.report.vo.CustomerAnalysisVO;
import com.fmc.erp.report.vo.CustomerCreditVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * 客户报表服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerReportServiceImpl implements ICustomerReportService {

    @Override
    public PageResult<CustomerAnalysisVO> getAnalysis(CustomerQueryDTO query) {
        CustomerAnalysisVO vo = new CustomerAnalysisVO();

        // 汇总数据
        CustomerAnalysisVO.AnalysisSummaryVO summary = new CustomerAnalysisVO.AnalysisSummaryVO();
        summary.setTotalCustomers(0);
        summary.setActiveCustomers(0);
        summary.setNewCustomers(0);
        summary.setLostCustomers(0);
        vo.setSummary(summary);

        vo.setByLevel(new ArrayList<>());
        vo.setRecords(new ArrayList<>());

        // 包装为分页结果
        return PageResult.of(new ArrayList<>(), 0, query.getSize(), query.getPage());
    }

    @Override
    public CustomerCreditVO getCreditAnalysis(CustomerQueryDTO query) {
        CustomerCreditVO vo = new CustomerCreditVO();

        // 汇总数据
        CustomerCreditVO.CreditSummaryVO summary = new CustomerCreditVO.CreditSummaryVO();
        summary.setTotalCreditLimit(BigDecimal.ZERO);
        summary.setTotalUsedCredit(BigDecimal.ZERO);
        summary.setTotalAvailableCredit(BigDecimal.ZERO);
        summary.setUtilizationRate(BigDecimal.ZERO);
        summary.setWarningCount(0);
        vo.setSummary(summary);

        vo.setRecords(new ArrayList<>());

        return vo;
    }
}
