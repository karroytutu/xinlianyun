package com.fmc.erp.report.service;

import com.fmc.erp.report.dto.OperationQueryDTO;
import com.fmc.erp.report.vo.DashboardVO;
import com.fmc.erp.report.vo.DeliveryEfficiencyVO;
import com.fmc.erp.report.vo.OrderCompletionVO;

/**
 * 运营报表服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IOperationReportService {

    /**
     * Dashboard数据
     *
     * @param query 查询条件
     * @return Dashboard数据
     */
    DashboardVO getDashboard(OperationQueryDTO query);

    /**
     * 订单完成率
     *
     * @param query 查询条件
     * @return 订单完成率
     */
    OrderCompletionVO getOrderCompletion(OperationQueryDTO query);

    /**
     * 配送效率
     *
     * @param query 查询条件
     * @return 配送效率
     */
    DeliveryEfficiencyVO getDeliveryEfficiency(OperationQueryDTO query);
}
