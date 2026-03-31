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
import com.fmc.erp.crm.dto.VisitCreateDTO;
import com.fmc.erp.crm.dto.VisitQueryDTO;
import com.fmc.erp.crm.entity.CustomerEntity;
import com.fmc.erp.crm.entity.VisitEntity;
import com.fmc.erp.crm.enums.VisitPurposeEnum;
import com.fmc.erp.crm.enums.VisitTypeEnum;
import com.fmc.erp.crm.mapper.CustomerMapper;
import com.fmc.erp.crm.mapper.VisitMapper;
import com.fmc.erp.crm.service.IVisitService;
import com.fmc.erp.crm.vo.VisitStatisticsVO;
import com.fmc.erp.crm.vo.VisitVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 拜访记录服务实现类
 * <p>
 * 提供销售人员拜访客户记录管理相关业务操作实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VisitServiceImpl implements IVisitService {

    private final VisitMapper visitMapper;
    private final CustomerMapper customerMapper;

    @Override
    public PageResult<VisitVO> pageVisits(VisitQueryDTO dto) {
        log.info("分页查询拜访记录: customerId={}, salespersonId={}", dto.getCustomerId(), dto.getSalespersonId());

        // 构建分页对象
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : CrmConstants.DEFAULT_PAGE;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : CrmConstants.DEFAULT_PAGE_SIZE;
        pageSize = Math.min(pageSize, CrmConstants.MAX_PAGE_SIZE);
        Page<VisitEntity> page = new Page<>(pageNum, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<VisitEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(VisitEntity::getIsDeleted, CrmConstants.NOT_DELETED);

        // 客户ID查询
        if (dto.getCustomerId() != null) {
            wrapper.eq(VisitEntity::getCustomerId, dto.getCustomerId());
        }

        // 拜访人ID查询
        if (dto.getSalespersonId() != null) {
            wrapper.eq(VisitEntity::getSalespersonId, dto.getSalespersonId());
        }

        // 拜访类型查询
        if (dto.getVisitType() != null) {
            wrapper.eq(VisitEntity::getVisitType, dto.getVisitType());
        }

        // 拜访目的查询
        if (dto.getVisitPurpose() != null) {
            wrapper.eq(VisitEntity::getVisitPurpose, dto.getVisitPurpose());
        }

        // 时间范围查询
        if (dto.getStartTime() != null) {
            wrapper.ge(VisitEntity::getVisitTime, dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            wrapper.le(VisitEntity::getVisitTime, dto.getEndTime());
        }

        // 按拜访时间倒序
        wrapper.orderByDesc(VisitEntity::getVisitTime);

        // 执行查询
        IPage<VisitEntity> entityPage = visitMapper.selectPage(page, wrapper);

        // 转换为VO
        List<VisitVO> voList = entityPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, entityPage.getTotal(), entityPage.getSize(), entityPage.getCurrent());
    }

    @Override
    public VisitVO getVisitById(Long id) {
        log.info("查询拜访记录详情: id={}", id);

        VisitEntity entity = visitMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.VISIT_NOT_FOUND, CrmErrorCode.MSG_VISIT_NOT_FOUND);
        }

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VisitVO createVisit(VisitCreateDTO dto) {
        log.info("创建拜访记录: customerId={}, salespersonId={}", dto.getCustomerId(), dto.getSalespersonId());

        // 1. 校验客户存在
        CustomerEntity customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null || customer.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        // 2. 校验拜访时间不能为未来时间
        if (dto.getVisitTime() != null && dto.getVisitTime().isAfter(LocalDateTime.now())) {
            throw new BizException(CrmErrorCode.VISIT_TIME_INVALID, CrmErrorCode.MSG_VISIT_TIME_INVALID);
        }

        // 3. 创建拜访记录实体
        VisitEntity entity = new VisitEntity();
        BeanUtils.copyProperties(dto, entity);
        
        // 设置客户名称（冗余字段）
        if (StrUtil.isBlank(dto.getCustomerName())) {
            entity.setCustomerName(customer.getCustomerName());
        }
        
        entity.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        // 4. 保存拜访记录
        visitMapper.insert(entity);

        log.info("创建拜访记录成功: id={}, customerId={}", entity.getId(), dto.getCustomerId());

        return convertToVO(entity);
    }

    @Override
    public VisitStatisticsVO getVisitStatistics(Long customerId, Long salespersonId) {
        log.info("获取拜访统计: customerId={}, salespersonId={}", customerId, salespersonId);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthStart = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime weekStart = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .withHour(0).withMinute(0).withSecond(0).withNano(0);

        VisitStatisticsVO vo = new VisitStatisticsVO();

        // 设置维度信息
        if (customerId != null) {
            CustomerEntity customer = customerMapper.selectById(customerId);
            vo.setDimensionId(customerId);
            vo.setDimensionName(customer != null ? customer.getCustomerName() : "");
        } else if (salespersonId != null) {
            vo.setDimensionId(salespersonId);
            vo.setDimensionName("销售员统计");
        }

        // 统计总拜访次数
        int totalVisits = countVisits(customerId, salespersonId, null, null);
        vo.setTotalVisits(totalVisits);

        // 统计本月拜访次数
        int thisMonthVisits = countVisits(customerId, salespersonId, monthStart, null);
        vo.setThisMonthVisits(thisMonthVisits);

        // 统计本周拜访次数
        int thisWeekVisits = countVisits(customerId, salespersonId, weekStart, null);
        vo.setThisWeekVisits(thisWeekVisits);

        // 计算平均拜访时长
        BigDecimal avgDuration = calculateAvgDuration(customerId, salespersonId);
        vo.setAvgDuration(avgDuration);

        // 拜访类型分布
        vo.setVisitTypeDistribution(getVisitTypeDistribution(customerId, salespersonId));

        // 拜访目的分布
        vo.setVisitPurposeDistribution(getVisitPurposeDistribution(customerId, salespersonId));

        return vo;
    }

    /**
     * 统计拜访次数
     */
    private int countVisits(Long customerId, Long salespersonId, LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<VisitEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(VisitEntity::getIsDeleted, CrmConstants.NOT_DELETED);
        
        if (customerId != null) {
            wrapper.eq(VisitEntity::getCustomerId, customerId);
        }
        if (salespersonId != null) {
            wrapper.eq(VisitEntity::getSalespersonId, salespersonId);
        }
        if (startTime != null) {
            wrapper.ge(VisitEntity::getVisitTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(VisitEntity::getVisitTime, endTime);
        }

        return Math.toIntExact(visitMapper.selectCount(wrapper));
    }

    /**
     * 计算平均拜访时长
     */
    private BigDecimal calculateAvgDuration(Long customerId, Long salespersonId) {
        LambdaQueryWrapper<VisitEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(VisitEntity::getIsDeleted, CrmConstants.NOT_DELETED)
                .isNotNull(VisitEntity::getVisitDuration);
        
        if (customerId != null) {
            wrapper.eq(VisitEntity::getCustomerId, customerId);
        }
        if (salespersonId != null) {
            wrapper.eq(VisitEntity::getSalespersonId, salespersonId);
        }

        List<VisitEntity> visits = visitMapper.selectList(wrapper);
        if (visits.isEmpty()) {
            return BigDecimal.ZERO;
        }

        double avg = visits.stream()
                .filter(v -> v.getVisitDuration() != null)
                .mapToInt(VisitEntity::getVisitDuration)
                .average()
                .orElse(0.0);

        return BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 获取拜访类型分布
     */
    private Map<String, Integer> getVisitTypeDistribution(Long customerId, Long salespersonId) {
        Map<String, Integer> distribution = new HashMap<>();
        
        for (VisitTypeEnum type : VisitTypeEnum.values()) {
            LambdaQueryWrapper<VisitEntity> wrapper = Wrappers.lambdaQuery();
            wrapper.eq(VisitEntity::getIsDeleted, CrmConstants.NOT_DELETED)
                    .eq(VisitEntity::getVisitType, type.getCode());
            
            if (customerId != null) {
                wrapper.eq(VisitEntity::getCustomerId, customerId);
            }
            if (salespersonId != null) {
                wrapper.eq(VisitEntity::getSalespersonId, salespersonId);
            }

            int count = Math.toIntExact(visitMapper.selectCount(wrapper));
            if (count > 0) {
                distribution.put(type.getName(), count);
            }
        }

        return distribution;
    }

    /**
     * 获取拜访目的分布
     */
    private Map<String, Integer> getVisitPurposeDistribution(Long customerId, Long salespersonId) {
        Map<String, Integer> distribution = new HashMap<>();
        
        for (VisitPurposeEnum purpose : VisitPurposeEnum.values()) {
            LambdaQueryWrapper<VisitEntity> wrapper = Wrappers.lambdaQuery();
            wrapper.eq(VisitEntity::getIsDeleted, CrmConstants.NOT_DELETED)
                    .eq(VisitEntity::getVisitPurpose, purpose.getCode());
            
            if (customerId != null) {
                wrapper.eq(VisitEntity::getCustomerId, customerId);
            }
            if (salespersonId != null) {
                wrapper.eq(VisitEntity::getSalespersonId, salespersonId);
            }

            int count = Math.toIntExact(visitMapper.selectCount(wrapper));
            if (count > 0) {
                distribution.put(purpose.getName(), count);
            }
        }

        return distribution;
    }

    /**
     * 转换为拜访记录VO
     *
     * @param entity 拜访记录实体
     * @return 拜访记录VO
     */
    private VisitVO convertToVO(VisitEntity entity) {
        VisitVO vo = new VisitVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setVisitTypeName(VisitTypeEnum.getNameByCode(entity.getVisitType()));
        vo.setVisitPurposeName(VisitPurposeEnum.getNameByCode(entity.getVisitPurpose()));
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }
}
