package com.fmc.erp.report.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.report.dto.PurchaseQueryDTO;
import com.fmc.erp.report.vo.PurchaseStatisticsVO;
import com.fmc.erp.report.vo.SupplierPurchaseSummaryVO;

/**
 * 采购报表服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IPurchaseReportService {

    /**
     * 采购统计
     *
     * @param query 查询条件
     * @return 采购统计
     */
    PurchaseStatisticsVO getStatistics(PurchaseQueryDTO query);

    /**
     * 供应商采购汇总
     *
     * @param query 查询条件
     * @return 供应商采购汇总
     */
    PageResult<SupplierPurchaseSummaryVO> getSupplierSummary(PurchaseQueryDTO query);
}
