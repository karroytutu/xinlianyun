package com.fmc.erp.report.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.client.ReportFinanceClient;
import com.fmc.erp.report.dto.FinanceQueryDTO;
import com.fmc.erp.report.dto.client.CashflowDTO;
import com.fmc.erp.report.dto.client.PayableStatisticsDTO;
import com.fmc.erp.report.dto.client.ReceivableStatisticsDTO;
import com.fmc.erp.report.service.IFinanceReportService;
import com.fmc.erp.report.vo.CashflowVO;
import com.fmc.erp.report.vo.FinanceIncomeExpenseVO;
import com.fmc.erp.report.vo.PayableAgingVO;
import com.fmc.erp.report.vo.ReceivableAgingVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 财务报表服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceReportServiceImpl implements IFinanceReportService {

    private final ReportFinanceClient financeClient;

    @Override
    public FinanceIncomeExpenseVO getIncomeExpense(FinanceQueryDTO query) {
        FinanceIncomeExpenseVO vo = new FinanceIncomeExpenseVO();

        FinanceIncomeExpenseVO.PeriodVO period = new FinanceIncomeExpenseVO.PeriodVO();
        period.setStartDate(query.getStartDate());
        period.setEndDate(query.getEndDate());
        vo.setPeriod(period);

        // 汇总数据
        FinanceIncomeExpenseVO.IncomeExpenseSummaryVO summary = new FinanceIncomeExpenseVO.IncomeExpenseSummaryVO();
        summary.setTotalIncome(BigDecimal.ZERO);
        summary.setTotalExpense(BigDecimal.ZERO);
        summary.setNetIncome(BigDecimal.ZERO);
        summary.setProfitMargin(BigDecimal.ZERO);
        vo.setSummary(summary);

        vo.setByType(new ArrayList<>());
        vo.setExpenseBreakdown(new ArrayList<>());
        vo.setTrend(new ArrayList<>());

        return vo;
    }

    @Override
    public ReceivableAgingVO getReceivableAging(FinanceQueryDTO query) {
        ReceivableAgingVO vo = new ReceivableAgingVO();
        vo.setAsOfDate(query.getAsOfDate());

        try {
            Result<ReceivableStatisticsDTO> result = financeClient.getReceivableStatistics(
                    query.getCustomerId(), query.getAsOfDate());

            if (result.isSuccess() && result.getData() != null) {
                ReceivableStatisticsDTO data = result.getData();

                // 汇总数据
                ReceivableAgingVO.AgingSummaryVO summary = new ReceivableAgingVO.AgingSummaryVO();
                summary.setTotalReceivable(data.getTotalReceivable());
                summary.setCustomerCount(data.getCustomerCount());
                summary.setOverdueAmount(data.getOverdueAmount());
                summary.setOverdueRate(data.getOverdueRate());
                vo.setSummary(summary);

                // 账龄分布
                if (data.getAgingDistribution() != null) {
                    List<ReceivableAgingVO.AgingDistributionVO> agingDistribution = new ArrayList<>();
                    for (ReceivableStatisticsDTO.AgingDistributionDTO item : data.getAgingDistribution()) {
                        ReceivableAgingVO.AgingDistributionVO distribution = new ReceivableAgingVO.AgingDistributionVO();
                        BeanUtil.copyProperties(item, distribution);
                        agingDistribution.add(distribution);
                    }
                    vo.setAgingDistribution(agingDistribution);
                }

                // 逾期排行
                if (data.getTopOverdue() != null) {
                    List<ReceivableAgingVO.TopOverdueVO> topOverdue = new ArrayList<>();
                    for (ReceivableStatisticsDTO.TopOverdueDTO item : data.getTopOverdue()) {
                        ReceivableAgingVO.TopOverdueVO overdue = new ReceivableAgingVO.TopOverdueVO();
                        BeanUtil.copyProperties(item, overdue);
                        topOverdue.add(overdue);
                    }
                    vo.setTopOverdue(topOverdue);
                }
            }
        } catch (Exception e) {
            log.warn("获取应收账龄数据失败: {}", e.getMessage());
            vo.setSummary(new ReceivableAgingVO.AgingSummaryVO());
        }

        return vo;
    }

    @Override
    public PayableAgingVO getPayableAging(FinanceQueryDTO query) {
        PayableAgingVO vo = new PayableAgingVO();
        vo.setAsOfDate(query.getAsOfDate());

        try {
            Result<PayableStatisticsDTO> result = financeClient.getPayableStatistics(
                    query.getSupplierId(), query.getAsOfDate());

            if (result.isSuccess() && result.getData() != null) {
                PayableStatisticsDTO data = result.getData();

                // 汇总数据
                PayableAgingVO.PayableSummaryVO summary = new PayableAgingVO.PayableSummaryVO();
                summary.setTotalPayable(data.getTotalPayable());
                summary.setSupplierCount(data.getSupplierCount());
                summary.setOverdueAmount(data.getOverdueAmount());
                summary.setOverdueRate(data.getOverdueRate());
                vo.setSummary(summary);

                // 账龄分布
                if (data.getAgingDistribution() != null) {
                    List<PayableAgingVO.AgingDistributionVO> agingDistribution = new ArrayList<>();
                    for (PayableStatisticsDTO.AgingDistributionDTO item : data.getAgingDistribution()) {
                        PayableAgingVO.AgingDistributionVO distribution = new PayableAgingVO.AgingDistributionVO();
                        BeanUtil.copyProperties(item, distribution);
                        agingDistribution.add(distribution);
                    }
                    vo.setAgingDistribution(agingDistribution);
                }

                // 按供应商数据
                if (data.getBySupplier() != null) {
                    List<PayableAgingVO.BySupplierVO> bySupplier = new ArrayList<>();
                    for (PayableStatisticsDTO.BySupplierDTO item : data.getBySupplier()) {
                        PayableAgingVO.BySupplierVO supplier = new PayableAgingVO.BySupplierVO();
                        BeanUtil.copyProperties(item, supplier);
                        bySupplier.add(supplier);
                    }
                    vo.setBySupplier(bySupplier);
                }
            }
        } catch (Exception e) {
            log.warn("获取应付账龄数据失败: {}", e.getMessage());
            vo.setSummary(new PayableAgingVO.PayableSummaryVO());
        }

        return vo;
    }

    @Override
    public CashflowVO getCashflow(FinanceQueryDTO query) {
        CashflowVO vo = new CashflowVO();

        CashflowVO.PeriodVO period = new CashflowVO.PeriodVO();
        period.setStartDate(query.getStartDate());
        period.setEndDate(query.getEndDate());
        vo.setPeriod(period);

        try {
            Result<CashflowDTO> result = financeClient.getCashflow(query.getStartDate(), query.getEndDate());

            if (result.isSuccess() && result.getData() != null) {
                CashflowDTO data = result.getData();

                // 汇总数据
                CashflowVO.CashflowSummaryVO summary = new CashflowVO.CashflowSummaryVO();
                summary.setOpeningBalance(data.getOpeningBalance());
                summary.setClosingBalance(data.getClosingBalance());
                summary.setNetCashFlow(data.getNetCashFlow());
                vo.setSummary(summary);

                // 经营活动
                if (data.getOperatingActivities() != null) {
                    vo.setOperatingActivities(convertActivity(data.getOperatingActivities()));
                }

                // 投资活动
                if (data.getInvestingActivities() != null) {
                    vo.setInvestingActivities(convertActivity(data.getInvestingActivities()));
                }

                // 筹资活动
                if (data.getFinancingActivities() != null) {
                    vo.setFinancingActivities(convertActivity(data.getFinancingActivities()));
                }
            }
        } catch (Exception e) {
            log.warn("获取现金流数据失败: {}", e.getMessage());
            vo.setSummary(new CashflowVO.CashflowSummaryVO());
        }

        return vo;
    }

    private CashflowVO.CashflowActivityVO convertActivity(CashflowDTO.CashflowActivityDTO dto) {
        CashflowVO.CashflowActivityVO vo = new CashflowVO.CashflowActivityVO();
        vo.setCashInflow(dto.getCashInflow());
        vo.setCashOutflow(dto.getCashOutflow());
        vo.setNetCashFlow(dto.getNetCashFlow());

        if (dto.getDetails() != null) {
            List<CashflowVO.CashflowDetailVO> details = new ArrayList<>();
            for (CashflowDTO.CashflowDetailDTO item : dto.getDetails()) {
                CashflowVO.CashflowDetailVO detail = new CashflowVO.CashflowDetailVO();
                detail.setItem(item.getItem());
                detail.setAmount(item.getAmount());
                details.add(detail);
            }
            vo.setDetails(details);
        }

        return vo;
    }
}
