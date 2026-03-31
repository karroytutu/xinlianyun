package com.fmc.erp.crm.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.crm.dto.ComplaintCreateDTO;
import com.fmc.erp.crm.dto.ComplaintHandleDTO;
import com.fmc.erp.crm.dto.ComplaintQueryDTO;
import com.fmc.erp.crm.dto.StatusChangeDTO;
import com.fmc.erp.crm.vo.ComplaintVO;

/**
 * 投诉建议服务接口
 * <p>
 * 提供客户投诉建议管理相关业务操作
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IComplaintService {

    /**
     * 分页查询投诉建议
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    PageResult<ComplaintVO> pageComplaints(ComplaintQueryDTO dto);

    /**
     * 根据ID查询投诉建议详情
     *
     * @param id 投诉记录ID
     * @return 投诉建议详情
     */
    ComplaintVO getComplaintById(Long id);

    /**
     * 创建投诉建议
     *
     * @param dto 创建DTO
     * @return 创建后的投诉建议信息
     */
    ComplaintVO createComplaint(ComplaintCreateDTO dto);

    /**
     * 处理投诉建议
     *
     * @param id  投诉记录ID
     * @param dto 处理DTO
     */
    void handleComplaint(Long id, ComplaintHandleDTO dto);

    /**
     * 变更投诉状态
     *
     * @param id  投诉记录ID
     * @param dto 状态变更DTO
     */
    void changeComplaintStatus(Long id, StatusChangeDTO dto);

    /**
     * 满意度评价
     *
     * @param id           投诉记录ID
     * @param satisfaction 满意度评分（1-5）
     * @param feedback     客户反馈
     */
    void evaluateSatisfaction(Long id, Integer satisfaction, String feedback);
}
