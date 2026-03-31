package com.fmc.erp.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.report.entity.ReportHistoryEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

/**
 * 报表历史数据 Mapper 接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface ReportHistoryMapper extends BaseMapper<ReportHistoryEntity> {

    /**
     * 根据模板ID和报表日期查询历史数据
     *
     * @param templateId 模板ID
     * @param reportDate 报表日期
     * @return 报表历史数据实体
     */
    ReportHistoryEntity selectByTemplateAndDate(@Param("templateId") Long templateId, @Param("reportDate") LocalDate reportDate);
}
