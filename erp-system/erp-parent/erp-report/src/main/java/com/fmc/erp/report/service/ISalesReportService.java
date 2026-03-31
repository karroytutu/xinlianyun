package com.fmc.erp.report.service;

import com.fmc.erp.report.dto.SalesQueryDTO;
import com.fmc.erp.report.vo.*;

/**
 * 销售报表服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface ISalesReportService {

    /**
     * 销售日报
     *
     * @param query 查询条件
     * @return 销售日报
     */
    SalesDailyVO getDailyReport(SalesQueryDTO query);

    /**
     * 销售月报
     *
     * @param query 查询条件
     * @return 销售月报
     */
    SalesMonthlyVO getMonthlyReport(SalesQueryDTO query);

    /**
     * 客户销售排行
     *
     * @param query 查询条件
     * @return 销售排行
     */
    SalesRankingVO getCustomerRanking(SalesQueryDTO query);

    /**
     * 商品销售排行
     *
     * @param query 查询条件
     * @return 销售排行
     */
    SalesRankingVO getProductRanking(SalesQueryDTO query);

    /**
     * 销售员业绩
     *
     * @param query 查询条件
     * @return 业绩数据
     */
    SalespersonPerformanceVO getSalespersonPerformance(SalesQueryDTO query);

    /**
     * 销售趋势
     *
     * @param query 查询条件
     * @return 趋势数据
     */
    SalesTrendVO getSalesTrend(SalesQueryDTO query);
}
