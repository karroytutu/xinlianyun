package com.fmc.erp.report.service;

import com.fmc.erp.report.dto.SupplierQueryDTO;
import com.fmc.erp.report.vo.SupplierAnalysisVO;
import com.fmc.erp.report.vo.SupplierDeliveryVO;

/**
 * 供应商报表服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface ISupplierReportService {

    /**
     * 供应商分析
     *
     * @param query 查询条件
     * @return 供应商分析
     */
    SupplierAnalysisVO getAnalysis(SupplierQueryDTO query);

    /**
     * 供应商交付分析
     *
     * @param query 查询条件
     * @return 交付分析
     */
    SupplierDeliveryVO getDeliveryAnalysis(SupplierQueryDTO query);
}
