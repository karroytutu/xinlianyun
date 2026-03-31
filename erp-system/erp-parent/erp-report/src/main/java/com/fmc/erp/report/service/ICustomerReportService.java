package com.fmc.erp.report.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.report.dto.CustomerQueryDTO;
import com.fmc.erp.report.vo.CustomerAnalysisVO;
import com.fmc.erp.report.vo.CustomerCreditVO;

/**
 * 客户报表服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface ICustomerReportService {

    /**
     * 客户分析
     *
     * @param query 查询条件
     * @return 客户分析
     */
    PageResult<CustomerAnalysisVO> getAnalysis(CustomerQueryDTO query);

    /**
     * 客户信用分析
     *
     * @param query 查询条件
     * @return 客户信用
     */
    CustomerCreditVO getCreditAnalysis(CustomerQueryDTO query);
}
