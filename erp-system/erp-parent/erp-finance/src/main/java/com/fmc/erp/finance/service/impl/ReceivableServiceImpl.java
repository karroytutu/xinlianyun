package com.fmc.erp.finance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.finance.dto.ReceivableAdjustDTO;
import com.fmc.erp.finance.dto.ReceivableCreateDTO;
import com.fmc.erp.finance.dto.ReceivableOffsetDTO;
import com.fmc.erp.finance.dto.ReceivableQueryDTO;
import com.fmc.erp.finance.entity.Receivable;
import com.fmc.erp.finance.enums.ReceivableStatusEnum;
import com.fmc.erp.finance.enums.ReceivableTypeEnum;
import com.fmc.erp.finance.enums.SettlementTypeEnum;
import com.fmc.erp.finance.mapper.ReceivableMapper;
import com.fmc.erp.finance.mapper.SettlementLogMapper;
import com.fmc.erp.finance.service.IReceivableService;
import com.fmc.erp.finance.util.SequenceGenerator;
import com.fmc.erp.finance.vo.ReceivableStatisticsVO;
import com.fmc.erp.finance.vo.ReceivableSummaryVO;
import com.fmc.erp.finance.vo.ReceivableVO;
import com.fmc.erp.finance.vo.SettlementLogVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 应收账款服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReceivableServiceImpl implements IReceivableService {

    private final ReceivableMapper receivableMapper;
    private final SettlementLogMapper settlementLogMapper;
    private final SequenceGenerator sequenceGenerator;

    @Override
    public PageResult<ReceivableVO> pageReceivables(ReceivableQueryDTO dto) {
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : 1;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : 10;
        Page<Receivable> page = new Page<>(pageNum, pageSize);

        var resultPage = receivableMapper.selectReceivablePage(
                page,
                dto.getCustomerId(),
                dto.getStatus(),
                dto.getStartDate(),
                dto.getEndDate(),
                dto.getKeyword(),
                dto.getOverdueStatus()
        );

        List<ReceivableVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, resultPage.getTotal(), resultPage.getSize(), resultPage.getCurrent());
    }

    @Override
    public ReceivableVO getReceivableById(Long id) {
        Receivable receivable = receivableMapper.selectById(id);
        if (receivable == null || receivable.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "应收账款不存在");
        }

        ReceivableVO vo = convertToVO(receivable);

        // 查询核销日志
        var logs = settlementLogMapper.selectByReceivableId(id);
        vo.setSettlementLogs(logs.stream()
                .map(this::convertToSettlementLogVO)
                .collect(Collectors.toList()));

        return vo;
    }

    @Override
    public ReceivableVO getReceivableByOrderId(Long orderId) {
        Receivable receivable = receivableMapper.selectByOrderId(orderId);
        if (receivable == null || receivable.getIsDeleted() == 1) {
            return null;
        }
        return convertToVO(receivable);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReceivableVO createReceivable(ReceivableCreateDTO dto) {
        log.info("创建应收账款: orderNo={}, customerId={}", dto.getOrderNo(), dto.getCustomerId());

        // 幂等检查
        if (existsByOrderId(dto.getOrderId())) {
            log.warn("订单已存在应收账款: orderId={}", dto.getOrderId());
            throw new BizException(ResultCodeEnum.ALREADY_EXISTS, "该订单已生成应收账款");
        }

        Receivable receivable = new Receivable();
        BeanUtil.copyProperties(dto, receivable);
        receivable.setReceivableNo(sequenceGenerator.generateReceivableNo());
        receivable.setReceivedAmount(BigDecimal.ZERO);
        receivable.setRemainingAmount(dto.getOriginalAmount());
        receivable.setDiscountAmount(BigDecimal.ZERO);
        receivable.setStatus(ReceivableStatusEnum.PENDING.getCode());
        receivable.setOverdueDays(0);

        // 解析日期
        receivable.setBillingDate(LocalDate.parse(dto.getBillingDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        receivable.setDueDate(LocalDate.parse(dto.getDueDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        receivable.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        receivable.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        receivableMapper.insert(receivable);

        log.info("创建应收账款成功: receivableId={}, receivableNo={}", receivable.getId(), receivable.getReceivableNo());
        return convertToVO(receivable);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ReceivableVO> batchCreateReceivables(List<ReceivableCreateDTO> dtoList) {
        return dtoList.stream()
                .map(this::createReceivable)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustReceivable(Long id, ReceivableAdjustDTO dto) {
        log.info("调整应收账款: receivableId={}, adjustAmount={}", id, dto.getAdjustAmount());

        Receivable receivable = receivableMapper.selectById(id);
        if (receivable == null || receivable.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "应收账款不存在");
        }

        if (receivable.getStatus() == ReceivableStatusEnum.COMPLETED.getCode() ||
            receivable.getStatus() == ReceivableStatusEnum.SETTLED.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "已结清的应收账款不能调整");
        }

        BigDecimal adjustAmount = dto.getAdjustAmount();
        if (dto.getAdjustType() == 2) { // 减少
            adjustAmount = adjustAmount.negate();
        }

        BigDecimal newOriginalAmount = receivable.getOriginalAmount().add(adjustAmount);
        if (newOriginalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "调整后金额必须大于0");
        }

        receivable.setOriginalAmount(newOriginalAmount);
        receivable.setRemainingAmount(newOriginalAmount.subtract(receivable.getReceivedAmount()));
        receivable.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        receivableMapper.updateById(receivable);

        log.info("调整应收账款成功: receivableId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offsetReceivable(Long id, ReceivableOffsetDTO dto) {
        log.info("冲抵应收账款: receivableId={}, offsetAmount={}", id, dto.getOffsetAmount());

        Receivable receivable = receivableMapper.selectById(id);
        if (receivable == null || receivable.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "应收账款不存在");
        }

        if (dto.getOffsetAmount().compareTo(receivable.getRemainingAmount()) > 0) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "冲抵金额不能超过剩余金额");
        }

        BigDecimal beforeAmount = receivable.getRemainingAmount();
        BigDecimal newRemainingAmount = receivable.getRemainingAmount().subtract(dto.getOffsetAmount());

        receivable.setReceivedAmount(receivable.getReceivedAmount().add(dto.getOffsetAmount()));
        receivable.setRemainingAmount(newRemainingAmount);

        if (newRemainingAmount.compareTo(BigDecimal.ZERO) == 0) {
            receivable.setStatus(ReceivableStatusEnum.SETTLED.getCode());
            receivable.setSettledAt(LocalDateTime.now());
        } else {
            receivable.setStatus(ReceivableStatusEnum.PARTIAL.getCode());
        }

        receivable.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        receivableMapper.updateById(receivable);

        // 记录核销日志
        var settlementLog = new com.fmc.erp.finance.entity.SettlementLog();
        settlementLog.setSettlementNo(sequenceGenerator.generateSettlementNo());
        settlementLog.setSettlementType(SettlementTypeEnum.OFFSET_SETTLE.getCode());
        settlementLog.setReceivableId(id);
        settlementLog.setSettlementAmount(dto.getOffsetAmount());
        settlementLog.setBeforeAmount(beforeAmount);
        settlementLog.setAfterAmount(newRemainingAmount);
        settlementLog.setSettlementDate(LocalDate.now());
        settlementLog.setRemark(dto.getRemark());
        settlementLog.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        settlementLog.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        settlementLogMapper.insert(settlementLog);

        log.info("冲抵应收账款成功: receivableId={}", id);
    }

    @Override
    public PageResult<ReceivableVO> getOverdueReceivables(Integer page, Integer size, Integer overdueDays, Long customerId) {
        int pageNum = page != null && page > 0 ? page : 1;
        int pageSize = size != null && size > 0 ? size : 10;
        Page<Receivable> pageParam = new Page<>(pageNum, pageSize);

        var resultPage = receivableMapper.selectOverdueReceivables(pageParam, overdueDays, customerId);

        List<ReceivableVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, resultPage.getTotal(), resultPage.getSize(), resultPage.getCurrent());
    }

    @Override
    public ReceivableStatisticsVO getReceivableStatistics(Long customerId, String startDate, String endDate) {
        // TODO: 实现统计查询
        return new ReceivableStatisticsVO();
    }

    @Override
    public ReceivableSummaryVO getCustomerReceivableSummary(Long customerId) {
        ReceivableSummaryVO vo = new ReceivableSummaryVO();
        vo.setCustomerId(customerId);

        BigDecimal totalReceivable = receivableMapper.selectTotalReceivableByCustomerId(customerId);
        BigDecimal totalReceived = receivableMapper.selectTotalReceivedByCustomerId(customerId);
        BigDecimal overdueAmount = receivableMapper.selectOverdueAmountByCustomerId(customerId);

        vo.setTotalReceivableAmount(totalReceivable != null ? totalReceivable : BigDecimal.ZERO);
        vo.setTotalReceivedAmount(totalReceived != null ? totalReceived : BigDecimal.ZERO);
        vo.setTotalRemainingAmount(vo.getTotalReceivableAmount().subtract(vo.getTotalReceivedAmount()));
        vo.setOverdueAmount(overdueAmount != null ? overdueAmount : BigDecimal.ZERO);

        return vo;
    }

    @Override
    public boolean existsByOrderId(Long orderId) {
        return receivableMapper.selectByOrderId(orderId) != null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOverdueReceivables() {
        log.info("执行应收账款逾期检查");

        LocalDate today = LocalDate.now();
        List<Receivable> unsettledReceivables = receivableMapper.selectUnsettledReceivables();

        int overdueCount = 0;
        for (Receivable receivable : unsettledReceivables) {
            if (receivable.getDueDate().isBefore(today)) {
                int overdueDays = (int) ChronoUnit.DAYS.between(receivable.getDueDate(), today);
                receivable.setOverdueDays(overdueDays);
                receivable.setStatus(ReceivableStatusEnum.OVERDUE.getCode());
                receivable.setUpdatedBy(-1L); // 系统操作
                receivableMapper.updateById(receivable);
                overdueCount++;
            }
        }

        log.info("应收账款逾期检查完成: 发现{}笔逾期", overdueCount);
    }

    private ReceivableVO convertToVO(Receivable receivable) {
        ReceivableVO vo = new ReceivableVO();
        BeanUtil.copyProperties(receivable, vo);
        vo.setId(String.valueOf(receivable.getId()));

        // 设置应收类型名称
        for (ReceivableTypeEnum typeEnum : ReceivableTypeEnum.values()) {
            if (typeEnum.getCode() == receivable.getReceivableType()) {
                vo.setReceivableTypeName(typeEnum.getDesc());
                break;
            }
        }

        // 设置状态名称
        for (ReceivableStatusEnum statusEnum : ReceivableStatusEnum.values()) {
            if (statusEnum.getCode() == receivable.getStatus()) {
                vo.setStatusName(statusEnum.getDesc());
                break;
            }
        }

        return vo;
    }

    private SettlementLogVO convertToSettlementLogVO(com.fmc.erp.finance.entity.SettlementLog log) {
        SettlementLogVO vo = new SettlementLogVO();
        BeanUtil.copyProperties(log, vo);
        vo.setId(String.valueOf(log.getId()));

        for (SettlementTypeEnum typeEnum : SettlementTypeEnum.values()) {
            if (typeEnum.getCode() == log.getSettlementType()) {
                vo.setSettlementTypeName(typeEnum.getDesc());
                break;
            }
        }

        return vo;
    }
}
