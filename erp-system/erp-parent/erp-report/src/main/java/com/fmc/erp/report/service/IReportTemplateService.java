package com.fmc.erp.report.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.report.dto.ReportTemplateCreateDTO;
import com.fmc.erp.report.dto.ReportTemplateQueryDTO;
import com.fmc.erp.report.dto.ReportTemplateUpdateDTO;
import com.fmc.erp.report.vo.CacheRefreshResultVO;
import com.fmc.erp.report.vo.ReportTemplateVO;

/**
 * 报表模板服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IReportTemplateService {

    /**
     * 分页查询模板
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<ReportTemplateVO> pageTemplates(ReportTemplateQueryDTO query);

    /**
     * 根据ID查询模板
     *
     * @param id 模板ID
     * @return 模板详情
     */
    ReportTemplateVO getTemplateById(Long id);

    /**
     * 根据编码查询模板
     *
     * @param code 模板编码
     * @return 模板详情
     */
    ReportTemplateVO getTemplateByCode(String code);

    /**
     * 创建模板
     *
     * @param dto 创建DTO
     * @return 创建后的模板VO
     */
    ReportTemplateVO createTemplate(ReportTemplateCreateDTO dto);

    /**
     * 更新模板
     *
     * @param id  模板ID
     * @param dto 更新DTO
     * @return 更新后的模板VO
     */
    ReportTemplateVO updateTemplate(Long id, ReportTemplateUpdateDTO dto);

    /**
     * 删除模板
     *
     * @param id 模板ID
     */
    void deleteTemplate(Long id);

    /**
     * 刷新缓存
     *
     * @param id 模板ID
     * @return 刷新结果
     */
    CacheRefreshResultVO refreshCache(Long id);
}
