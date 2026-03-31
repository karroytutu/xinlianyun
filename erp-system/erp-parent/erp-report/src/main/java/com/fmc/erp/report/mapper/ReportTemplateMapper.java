package com.fmc.erp.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.report.entity.ReportTemplateEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 报表模板 Mapper 接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface ReportTemplateMapper extends BaseMapper<ReportTemplateEntity> {

    /**
     * 根据模板编码查询模板
     *
     * @param templateCode 模板编码
     * @return 报表模板实体
     */
    ReportTemplateEntity selectByCode(@Param("templateCode") String templateCode);
}
