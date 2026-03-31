package com.fmc.erp.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.report.entity.ReportTaskEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 报表任务调度 Mapper 接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface ReportTaskMapper extends BaseMapper<ReportTaskEntity> {

    /**
     * 查询待执行的任务
     *
     * @param now 当前时间
     * @return 待执行的任务列表
     */
    List<ReportTaskEntity> selectPendingTasks(@Param("now") LocalDateTime now);
}
