package com.fmc.erp.finance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.finance.dto.SettlementQueryDTO;
import com.fmc.erp.finance.entity.SettlementLog;
import com.fmc.erp.finance.enums.SettlementTypeEnum;
import com.fmc.erp.finance.mapper.SettlementLogMapper;
import com.fmc.erp.finance.service.ISettlementService;
import com.fmc.erp.finance.util.SequenceGenerator;
import com.fmc.erp.finance.vo.SettlementLogVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 核销服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementServiceImpl implements ISettlementService {

    private final SettlementLogMapper settlementLogMapper;
    private final SequenceGenerator sequenceGenerator;

    @Override
    public PageResult<SettlementLogVO> pageSettlementLogs(SettlementQueryDTO dto) {
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : 1;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : 10;
        Page<SettlementLog> page = new Page<>(pageNum, pageSize);

        IPage<SettlementLog> entityPage = settlementLogMapper.selectSettlementLogPage(
                page,
                dto.getSettlementType(),
                dto.getCustomerId(),
                dto.getSupplierId(),
                dto.getStartDate(),
                dto.getEndDate()
        );

        List<SettlementLogVO> voList = entityPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, entityPage.getTotal(), entityPage.getSize(), entityPage.getCurrent());
    }

    @Override
    public List<SettlementLogVO> getSettlementLogsByReceivableId(Long receivableId) {
        List<SettlementLog> logs = settlementLogMapper.selectByReceivableId(receivableId);
        return logs.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SettlementLogVO> getSettlementLogsByPayableId(Long payableId) {
        List<SettlementLog> logs = settlementLogMapper.selectByPayableId(payableId);
        return logs.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SettlementLogVO> getSettlementLogsByReceiptId(Long receiptId) {
        List<SettlementLog> logs = settlementLogMapper.selectByReceiptId(receiptId);
        return logs.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SettlementLogVO> getSettlementLogsByPaymentId(Long paymentId) {
        List<SettlementLog> logs = settlementLogMapper.selectByPaymentId(paymentId);
        return logs.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordReceiptSettlement(Long receivableId, Long receiptId, BigDecimal settlementAmount,
                                         BigDecimal beforeAmount, BigDecimal afterAmount, String remark) {
        SettlementLog settlementLog = new SettlementLog();
        settlementLog.setSettlementNo(sequenceGenerator.generateSettlementNo());
        settlementLog.setSettlementType(SettlementTypeEnum.RECEIPT_SETTLE.getCode());
        settlementLog.setReceivableId(receivableId);
        settlementLog.setReceiptId(receiptId);
        settlementLog.setSettlementAmount(settlementAmount);
        settlementLog.setBeforeAmount(beforeAmount);
        settlementLog.setAfterAmount(afterAmount);
        settlementLog.setSettlementDate(LocalDate.now());
        settlementLog.setRemark(remark);
        settlementLog.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        settlementLog.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        settlementLogMapper.insert(settlementLog);

        log.info("记录收款核销日志: settlementNo={}, receivableId={}, receiptId={}, amount={}",
                settlementLog.getSettlementNo(), receivableId, receiptId, settlementAmount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordPaymentSettlement(Long payableId, Long paymentId, BigDecimal settlementAmount,
                                         BigDecimal beforeAmount, BigDecimal afterAmount, String remark) {
        SettlementLog settlementLog = new SettlementLog();
        settlementLog.setSettlementNo(sequenceGenerator.generateSettlementNo());
        settlementLog.setSettlementType(SettlementTypeEnum.PAYMENT_SETTLE.getCode());
        settlementLog.setPayableId(payableId);
        settlementLog.setPaymentId(paymentId);
        settlementLog.setSettlementAmount(settlementAmount);
        settlementLog.setBeforeAmount(beforeAmount);
        settlementLog.setAfterAmount(afterAmount);
        settlementLog.setSettlementDate(LocalDate.now());
        settlementLog.setRemark(remark);
        settlementLog.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        settlementLog.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        settlementLogMapper.insert(settlementLog);

        log.info("记录付款核销日志: settlementNo={}, payableId={}, paymentId={}, amount={}",
                settlementLog.getSettlementNo(), payableId, paymentId, settlementAmount);
    }

    private SettlementLogVO convertToVO(SettlementLog log) {
        SettlementLogVO vo = new SettlementLogVO();
        BeanUtil.copyProperties(log, vo);
        vo.setId(String.valueOf(log.getId()));

        // 设置核销类型名称
        for (SettlementTypeEnum typeEnum : SettlementTypeEnum.values()) {
            if (typeEnum.getCode() == log.getSettlementType()) {
                vo.setSettlementTypeName(typeEnum.getDesc());
                break;
            }
        }

        return vo;
    }
}
