package com.fmc.erp.report.service;

import com.fmc.erp.report.dto.FinanceQueryDTO;
import com.fmc.erp.report.vo.CashflowVO;
import com.fmc.erp.report.vo.FinanceIncomeExpenseVO;
import com.fmc.erp.report.vo.PayableAgingVO;
import com.fmc.erp.report.vo.ReceivableAgingVO;

/**
 * 财务报表服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IFinanceReportService {

    /**
     * 财务收支
     *
     * @param query 查询条件
     * @return 财务收支
     */
    FinanceIncomeExpenseVO getIncomeExpense(FinanceQueryDTO query);

    /**
     * 应收账龄
     *
     * @param query 查询条件
     * @return 应收账龄
     */
    ReceivableAgingVO getReceivableAging(FinanceQueryDTO query);

    /**
     * 应付账龄
     *
     * @param query 查询条件
     * @return 应付账龄
     */
    PayableAgingVO getPayableAging(FinanceQueryDTO query);

    /**
     * 现金流
     *
     * @param query 查询条件
     * @return 现金流
     */
    CashflowVO getCashflow(FinanceQueryDTO query);
}
