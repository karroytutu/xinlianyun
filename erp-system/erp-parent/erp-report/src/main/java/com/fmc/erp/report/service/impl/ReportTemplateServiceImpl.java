package com.fmc.erp.report.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.report.dto.ReportTemplateCreateDTO;
import com.fmc.erp.report.dto.ReportTemplateQueryDTO;
import com.fmc.erp.report.dto.ReportTemplateUpdateDTO;
import com.fmc.erp.report.entity.ReportTemplateEntity;
import com.fmc.erp.report.mapper.ReportTemplateMapper;
import com.fmc.erp.report.service.IReportTemplateService;
import com.fmc.erp.report.vo.CacheRefreshResultVO;
import com.fmc.erp.report.vo.ReportTemplateVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 报表模板服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportTemplateServiceImpl implements IReportTemplateService {

    private final ReportTemplateMapper templateMapper;

    @Override
    public PageResult<ReportTemplateVO> pageTemplates(ReportTemplateQueryDTO query) {
        int pageNum = query.getPage() != null && query.getPage() > 0 ? query.getPage() : 1;
        int pageSize = query.getSize() != null && query.getSize() > 0 ? query.getSize() : 10;
        Page<ReportTemplateEntity> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<ReportTemplateEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(ReportTemplateEntity::getIsDeleted, 0);

        if (StrUtil.isNotBlank(query.getTemplateCode())) {
            wrapper.eq(ReportTemplateEntity::getTemplateCode, query.getTemplateCode());
        }

        if (StrUtil.isNotBlank(query.getTemplateName())) {
            wrapper.like(ReportTemplateEntity::getTemplateName, query.getTemplateName());
        }

        if (StrUtil.isNotBlank(query.getReportType())) {
            wrapper.eq(ReportTemplateEntity::getReportType, query.getReportType());
        }

        if (query.getIsActive() != null) {
            wrapper.eq(ReportTemplateEntity::getIsActive, query.getIsActive());
        }

        wrapper.orderByDesc(ReportTemplateEntity::getCreatedAt);

        IPage<ReportTemplateEntity> entityPage = templateMapper.selectPage(page, wrapper);
        List<ReportTemplateVO> voList = entityPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, entityPage.getTotal(), entityPage.getSize(), entityPage.getCurrent());
    }

    @Override
    public ReportTemplateVO getTemplateById(Long id) {
        ReportTemplateEntity entity = templateMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(800101, "报表模板不存在");
        }
        return convertToVO(entity);
    }

    @Override
    public ReportTemplateVO getTemplateByCode(String code) {
        ReportTemplateEntity entity = templateMapper.selectByCode(code);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(800101, "报表模板不存在");
        }
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReportTemplateVO createTemplate(ReportTemplateCreateDTO dto) {
        log.info("创建报表模板: code={}", dto.getTemplateCode());

        // 校验编码唯一性
        checkCodeUnique(dto.getTemplateCode(), null);

        ReportTemplateEntity entity = new ReportTemplateEntity();
        BeanUtil.copyProperties(dto, entity);

        // 设置默认值
        if (entity.getReportCategory() == null) {
            entity.setReportCategory("DAILY");
        }
        if (entity.getCacheStrategy() == null) {
            entity.setCacheStrategy("SCHEDULED");
        }
        if (entity.getCacheExpireMinutes() == null) {
            entity.setCacheExpireMinutes(60);
        }
        if (entity.getIsActive() == null) {
            entity.setIsActive(1);
        }

        entity.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        templateMapper.insert(entity);

        log.info("创建报表模板成功: id={}, code={}", entity.getId(), entity.getTemplateCode());
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReportTemplateVO updateTemplate(Long id, ReportTemplateUpdateDTO dto) {
        log.info("更新报表模板: id={}", id);

        ReportTemplateEntity entity = templateMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(800101, "报表模板不存在");
        }

        BeanUtil.copyProperties(dto, entity);
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        templateMapper.updateById(entity);

        log.info("更新报表模板成功: id={}", id);
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long id) {
        log.info("删除报表模板: id={}", id);

        ReportTemplateEntity entity = templateMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(800101, "报表模板不存在");
        }

        entity.setIsDeleted(1);
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        templateMapper.updateById(entity);

        log.info("删除报表模板成功: id={}", id);
    }

    @Override
    public CacheRefreshResultVO refreshCache(Long id) {
        log.info("刷新报表缓存: id={}", id);

        ReportTemplateEntity entity = templateMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(800101, "报表模板不存在");
        }

        // 生成任务ID
        String taskId = "task_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);

        // TODO: 异步执行缓存刷新任务
        // 这里简化处理，实际应该提交到任务队列异步执行

        CacheRefreshResultVO result = new CacheRefreshResultVO();
        result.setTaskId(taskId);
        result.setStatus("PENDING");

        return result;
    }

    /**
     * 校验模板编码唯一性
     */
    private void checkCodeUnique(String code, Long excludeId) {
        LambdaQueryWrapper<ReportTemplateEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(ReportTemplateEntity::getTemplateCode, code)
                .eq(ReportTemplateEntity::getIsDeleted, 0);

        if (excludeId != null) {
            wrapper.ne(ReportTemplateEntity::getId, excludeId);
        }

        Long count = templateMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BizException(800102, "报表模板编码已存在");
        }
    }

    /**
     * 转换为VO
     */
    private ReportTemplateVO convertToVO(ReportTemplateEntity entity) {
        ReportTemplateVO vo = new ReportTemplateVO();
        BeanUtil.copyProperties(entity, vo);
        return vo;
    }
}
