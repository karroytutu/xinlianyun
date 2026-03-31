package com.fmc.erp.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.report.entity.ReportDataCacheEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 报表数据缓存 Mapper 接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface ReportDataCacheMapper extends BaseMapper<ReportDataCacheEntity> {

    /**
     * 根据模板ID和缓存键查询缓存数据
     *
     * @param templateId 模板ID
     * @param cacheKey   缓存键
     * @return 报表数据缓存实体
     */
    ReportDataCacheEntity selectByTemplateAndKey(@Param("templateId") Long templateId, @Param("cacheKey") String cacheKey);

    /**
     * 删除过期的缓存数据
     *
     * @return 删除的记录数
     */
    int deleteExpiredCache();
}
