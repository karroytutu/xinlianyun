package com.fmc.erp.crm.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.crm.dto.VisitCreateDTO;
import com.fmc.erp.crm.dto.VisitQueryDTO;
import com.fmc.erp.crm.vo.VisitStatisticsVO;
import com.fmc.erp.crm.vo.VisitVO;

/**
 * 拜访记录服务接口
 * <p>
 * 提供销售人员拜访客户记录管理相关业务操作
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IVisitService {

    /**
     * 分页查询拜访记录
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    PageResult<VisitVO> pageVisits(VisitQueryDTO dto);

    /**
     * 根据ID查询拜访记录详情
     *
     * @param id 拜访记录ID
     * @return 拜访记录详情
     */
    VisitVO getVisitById(Long id);

    /**
     * 创建拜访记录
     *
     * @param dto 创建DTO
     * @return 创建后的拜访记录信息
     */
    VisitVO createVisit(VisitCreateDTO dto);

    /**
     * 获取拜访统计数据
     *
     * @param customerId    客户ID（可选）
     * @param salespersonId 销售员ID（可选）
     * @return 拜访统计信息
     */
    VisitStatisticsVO getVisitStatistics(Long customerId, Long salespersonId);
}
