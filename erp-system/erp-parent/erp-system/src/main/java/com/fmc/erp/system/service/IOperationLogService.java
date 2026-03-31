package com.fmc.erp.system.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.system.dto.LogQueryDTO;
import com.fmc.erp.system.entity.OperationLogEntity;
import com.fmc.erp.system.vo.OperationLogVO;

/**
 * 操作日志服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IOperationLogService {

    /**
     * 分页查询操作日志
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<OperationLogVO> pageLogs(LogQueryDTO query);

    /**
     * 根据ID查询日志详情
     *
     * @param id 日志ID
     * @return 日志详情
     */
    OperationLogVO getLogById(Long id);

    /**
     * 保存操作日志
     *
     * @param entity 操作日志实体
     */
    void saveLog(OperationLogEntity entity);
}
