package com.fmc.erp.crm.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.crm.constant.CrmConstants;
import com.fmc.erp.crm.constant.CrmErrorCode;
import com.fmc.erp.crm.dto.ComplaintCreateDTO;
import com.fmc.erp.crm.dto.ComplaintHandleDTO;
import com.fmc.erp.crm.dto.ComplaintQueryDTO;
import com.fmc.erp.crm.dto.StatusChangeDTO;
import com.fmc.erp.crm.entity.ComplaintEntity;
import com.fmc.erp.crm.entity.CustomerEntity;
import com.fmc.erp.crm.enums.*;
import com.fmc.erp.crm.mapper.ComplaintMapper;
import com.fmc.erp.crm.mapper.CustomerMapper;
import com.fmc.erp.crm.service.IComplaintService;
import com.fmc.erp.crm.vo.ComplaintVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 投诉建议服务实现类
 * <p>
 * 提供客户投诉建议管理相关业务操作实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements IComplaintService {

    private final ComplaintMapper complaintMapper;
    private final CustomerMapper customerMapper;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 投诉单号序号缓存Key前缀
     */
    private static final String COMPLAINT_NO_SEQ_KEY = CrmConstants.CACHE_PREFIX + "complaint:seq:";

    @Override
    public PageResult<ComplaintVO> pageComplaints(ComplaintQueryDTO dto) {
        log.info("分页查询投诉建议: customerId={}, status={}", dto.getCustomerId(), dto.getStatus());

        // 构建分页对象
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : CrmConstants.DEFAULT_PAGE;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : CrmConstants.DEFAULT_PAGE_SIZE;
        pageSize = Math.min(pageSize, CrmConstants.MAX_PAGE_SIZE);
        Page<ComplaintEntity> page = new Page<>(pageNum, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<ComplaintEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(ComplaintEntity::getIsDeleted, CrmConstants.NOT_DELETED);

        // 客户ID查询
        if (dto.getCustomerId() != null) {
            wrapper.eq(ComplaintEntity::getCustomerId, dto.getCustomerId());
        }

        // 投诉类型查询
        if (dto.getComplaintType() != null) {
            wrapper.eq(ComplaintEntity::getComplaintType, dto.getComplaintType());
        }

        // 投诉分类查询
        if (dto.getComplaintCategory() != null) {
            wrapper.eq(ComplaintEntity::getComplaintCategory, dto.getComplaintCategory());
        }

        // 优先级查询
        if (dto.getPriority() != null) {
            wrapper.eq(ComplaintEntity::getPriority, dto.getPriority());
        }

        // 状态查询
        if (dto.getStatus() != null) {
            wrapper.eq(ComplaintEntity::getStatus, dto.getStatus());
        }

        // 处理人ID查询
        if (dto.getHandlerId() != null) {
            wrapper.eq(ComplaintEntity::getHandlerId, dto.getHandlerId());
        }

        // 时间范围查询
        if (dto.getStartTime() != null) {
            wrapper.ge(ComplaintEntity::getCreatedAt, dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            wrapper.le(ComplaintEntity::getCreatedAt, dto.getEndTime());
        }

        // 按创建时间倒序
        wrapper.orderByDesc(ComplaintEntity::getCreatedAt);

        // 执行查询
        IPage<ComplaintEntity> entityPage = complaintMapper.selectPage(page, wrapper);

        // 转换为VO
        List<ComplaintVO> voList = entityPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, entityPage.getTotal(), entityPage.getSize(), entityPage.getCurrent());
    }

    @Override
    public ComplaintVO getComplaintById(Long id) {
        log.info("查询投诉建议详情: id={}", id);

        ComplaintEntity entity = complaintMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.COMPLAINT_NOT_FOUND, CrmErrorCode.MSG_COMPLAINT_NOT_FOUND);
        }

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ComplaintVO createComplaint(ComplaintCreateDTO dto) {
        log.info("创建投诉建议: customerId={}, title={}", dto.getCustomerId(), dto.getTitle());

        // 1. 校验客户存在
        CustomerEntity customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null || customer.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        // 2. 生成投诉单号
        String complaintNo = generateComplaintNo();

        // 3. 创建投诉建议实体
        ComplaintEntity entity = new ComplaintEntity();
        BeanUtils.copyProperties(dto, entity);
        
        entity.setComplaintNo(complaintNo);
        // 设置客户名称（冗余字段）
        if (StrUtil.isBlank(dto.getCustomerName())) {
            entity.setCustomerName(customer.getCustomerName());
        }
        // 设置默认状态为待处理
        entity.setStatus(ComplaintStatusEnum.PENDING.getCode());
        // 设置默认优先级
        if (entity.getPriority() == null) {
            entity.setPriority(ComplaintPriorityEnum.NORMAL.getCode());
        }
        entity.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        // 4. 保存投诉建议
        complaintMapper.insert(entity);

        log.info("创建投诉建议成功: id={}, complaintNo={}", entity.getId(), complaintNo);

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleComplaint(Long id, ComplaintHandleDTO dto) {
        log.info("处理投诉建议: id={}, handlerId={}", id, dto.getHandlerId());

        // 1. 校验投诉建议存在
        ComplaintEntity entity = complaintMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.COMPLAINT_NOT_FOUND, CrmErrorCode.MSG_COMPLAINT_NOT_FOUND);
        }

        // 2. 校验状态（仅待处理和处理中状态可处理）
        if (entity.getStatus() != ComplaintStatusEnum.PENDING.getCode() 
                && entity.getStatus() != ComplaintStatusEnum.PROCESSING.getCode()) {
            throw new BizException(CrmErrorCode.COMPLAINT_STATUS_INVALID, 
                    "投诉状态不允许处理，当前状态：" + ComplaintStatusEnum.getNameByCode(entity.getStatus()));
        }

        // 3. 更新处理信息
        entity.setHandlerId(dto.getHandlerId());
        entity.setHandlerName(dto.getHandlerName());
        entity.setHandleResult(dto.getHandleResult());
        entity.setHandleAttachments(dto.getHandleAttachments());
        entity.setHandleTime(LocalDateTime.now());
        entity.setStatus(ComplaintStatusEnum.HANDLED.getCode());
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        complaintMapper.updateById(entity);

        log.info("处理投诉建议成功: id={}, status={}", id, entity.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeComplaintStatus(Long id, StatusChangeDTO dto) {
        log.info("变更投诉状态: id={}, targetStatus={}", id, dto.getStatus());

        // 1. 校验投诉建议存在
        ComplaintEntity entity = complaintMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.COMPLAINT_NOT_FOUND, CrmErrorCode.MSG_COMPLAINT_NOT_FOUND);
        }

        // 2. 校验状态转换规则
        if (!ComplaintStatusEnum.canTransit(entity.getStatus(), dto.getStatus())) {
            throw new BizException(CrmErrorCode.COMPLAINT_STATUS_INVALID,
                    "投诉状态不允许变更，当前状态：" + ComplaintStatusEnum.getNameByCode(entity.getStatus()) +
                    "，目标状态：" + ComplaintStatusEnum.getNameByCode(dto.getStatus()));
        }

        // 3. 更新状态
        entity.setStatus(dto.getStatus());
        if (StrUtil.isNotBlank(dto.getRemark())) {
            entity.setRemark(dto.getRemark());
        }
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        complaintMapper.updateById(entity);

        log.info("变更投诉状态成功: id={}, newStatus={}", id, dto.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluateSatisfaction(Long id, Integer satisfaction, String feedback) {
        log.info("满意度评价: id={}, satisfaction={}", id, satisfaction);

        // 1. 校验投诉建议存在
        ComplaintEntity entity = complaintMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.COMPLAINT_NOT_FOUND, CrmErrorCode.MSG_COMPLAINT_NOT_FOUND);
        }

        // 2. 校验状态（仅已处理状态可评价）
        if (entity.getStatus() != ComplaintStatusEnum.HANDLED.getCode()) {
            throw new BizException(CrmErrorCode.COMPLAINT_STATUS_INVALID, 
                    "仅已处理状态的投诉可以评价，当前状态：" + ComplaintStatusEnum.getNameByCode(entity.getStatus()));
        }

        // 3. 更新满意度评价
        entity.setSatisfaction(satisfaction);
        entity.setFeedback(feedback);
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        complaintMapper.updateById(entity);

        log.info("满意度评价成功: id={}, satisfaction={}", id, satisfaction);
    }

    /**
     * 生成投诉单号
     * <p>
     * 格式：CP + yyyyMMdd + 4位序号
     * </p>
     *
     * @return 投诉单号
     */
    private String generateComplaintNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String key = COMPLAINT_NO_SEQ_KEY + dateStr;
        
        Long seq = stringRedisTemplate.opsForValue().increment(key);
        if (seq != null && seq == 1) {
            // 设置过期时间为1天
            stringRedisTemplate.expire(key, 1, TimeUnit.DAYS);
        }
        
        return String.format("%s%s%04d", CrmConstants.COMPLAINT_NO_PREFIX, dateStr, seq);
    }

    /**
     * 转换为投诉建议VO
     *
     * @param entity 投诉建议实体
     * @return 投诉建议VO
     */
    private ComplaintVO convertToVO(ComplaintEntity entity) {
        ComplaintVO vo = new ComplaintVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setComplaintTypeName(ComplaintTypeEnum.getNameByCode(entity.getComplaintType()));
        vo.setComplaintCategoryName(ComplaintCategoryEnum.getNameByCode(entity.getComplaintCategory()));
        vo.setPriorityName(ComplaintPriorityEnum.getNameByCode(entity.getPriority()));
        vo.setStatusName(ComplaintStatusEnum.getNameByCode(entity.getStatus()));
        vo.setSatisfactionName(SatisfactionEnum.getNameByCode(entity.getSatisfaction()));
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }
}
