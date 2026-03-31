package com.fmc.erp.report.service;

import com.fmc.erp.report.dto.DeliveryQueryDTO;
import com.fmc.erp.report.vo.DeliveryEfficiencyVO;
import com.fmc.erp.report.vo.VehicleDeliveryVO;
import com.fmc.erp.report.vo.VehicleEfficiencyVO;

/**
 * 配送报表服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IDeliveryReportService {

    /**
     * 配送统计
     *
     * @param query 查询条件
     * @return 配送统计
     */
    VehicleDeliveryVO getStatistics(DeliveryQueryDTO query);

    /**
     * 配送效率
     *
     * @param query 查询条件
     * @return 配送效率
     */
    VehicleEfficiencyVO getEfficiency(DeliveryQueryDTO query);
}
