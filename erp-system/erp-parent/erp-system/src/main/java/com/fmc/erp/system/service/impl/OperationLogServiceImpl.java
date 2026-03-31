package com.fmc.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.system.constant.SystemErrorCode;
import com.fmc.erp.system.dto.LogQueryDTO;
import com.fmc.erp.system.entity.OperationLogEntity;
import com.fmc.erp.system.mapper.OperationLogMapper;
import com.fmc.erp.system.service.IOperationLogService;
import com.fmc.erp.system.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 操作日志服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements IOperationLogService {

    private final OperationLogMapper operationLogMapper;

    @Override
    public PageResult<OperationLogVO> pageLogs(LogQueryDTO query) {
        // 构建分页参数
        int page = query.getPage() != null ? query.getPage() : 1;
        int size = query.getSize() != null ? query.getSize() : 10;
        Page<OperationLogEntity> pageParam = new Page<>(page, size);

        // 构建查询条件
        LambdaQueryWrapper<OperationLogEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OperationLogEntity::getIsDeleted, 0);
        if (StringUtils.isNotBlank(query.getUsername())) {
            wrapper.like(OperationLogEntity::getUsername, query.getUsername());
        }
        if (StringUtils.isNotBlank(query.getOperationType())) {
            wrapper.eq(OperationLogEntity::getOperationType, query.getOperationType());
        }
        if (query.getStatus() != null) {
            wrapper.eq(OperationLogEntity::getStatus, query.getStatus());
        }
        if (query.getStartTime() != null) {
            wrapper.ge(OperationLogEntity::getCreatedAt, query.getStartTime());
        }
        if (query.getEndTime() != null) {
            wrapper.le(OperationLogEntity::getCreatedAt, query.getEndTime());
        }
        wrapper.orderByDesc(OperationLogEntity::getCreatedAt);

        // 执行分页查询
        IPage<OperationLogEntity> logPage = operationLogMapper.selectPage(pageParam, wrapper);

        // 转换为VO
        List<OperationLogVO> records = logPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(records, logPage.getTotal(), logPage.getSize(), logPage.getCurrent());
    }

    @Override
    public OperationLogVO getLogById(Long id) {
        // 查询日志
        OperationLogEntity entity = operationLogMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(SystemErrorCode.LOG_NOT_FOUND, SystemErrorCode.MSG_LOG_NOT_FOUND);
        }

        return convertToVO(entity);
    }

    @Override
    public void saveLog(OperationLogEntity entity) {
        operationLogMapper.insert(entity);
        log.debug("保存操作日志: traceId={}, operationType={}", entity.getTraceId(), entity.getOperationType());
    }

    /**
     * 转换实体为VO
     */
    private OperationLogVO convertToVO(OperationLogEntity entity) {
        OperationLogVO vo = new OperationLogVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
