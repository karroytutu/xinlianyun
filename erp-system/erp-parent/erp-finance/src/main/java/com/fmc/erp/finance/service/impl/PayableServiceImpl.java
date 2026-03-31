package com.fmc.erp.finance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.finance.dto.PayableAdjustDTO;
import com.fmc.erp.finance.dto.PayableCreateDTO;
import com.fmc.erp.finance.dto.PayableOffsetDTO;
import com.fmc.erp.finance.dto.PayableQueryDTO;
import com.fmc.erp.finance.entity.Payable;
import com.fmc.erp.finance.enums.PayableStatusEnum;
import com.fmc.erp.finance.enums.PayableTypeEnum;
import com.fmc.erp.finance.enums.SettlementTypeEnum;
import com.fmc.erp.finance.mapper.PayableMapper;
import com.fmc.erp.finance.mapper.SettlementLogMapper;
import com.fmc.erp.finance.service.IPayableService;
import com.fmc.erp.finance.util.SequenceGenerator;
import com.fmc.erp.finance.vo.PayableStatisticsVO;
import com.fmc.erp.finance.vo.PayableSummaryVO;
import com.fmc.erp.finance.vo.PayableVO;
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
 * 应付账款服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PayableServiceImpl implements IPayableService {

    private final PayableMapper payableMapper;
    private final SettlementLogMapper settlementLogMapper;
    private final SequenceGenerator sequenceGenerator;

    @Override
    public PageResult<PayableVO> pagePayables(PayableQueryDTO dto) {
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : 1;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : 10;
        Page<Payable> page = new Page<>(pageNum, pageSize);

        var resultPage = payableMapper.selectPayablePage(
                page,
                dto.getSupplierId(),
                dto.getStatus(),
                dto.getStartDate(),
                dto.getEndDate(),
                dto.getKeyword()
        );

        List<PayableVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, resultPage.getTotal(), resultPage.getSize(), resultPage.getCurrent());
    }

    @Override
    public PayableVO getPayableById(Long id) {
        Payable payable = payableMapper.selectById(id);
        if (payable == null || payable.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "应付账款不存在");
        }

        PayableVO vo = convertToVO(payable);

        // 查询核销日志
        var logs = settlementLogMapper.selectByPayableId(id);
        vo.setSettlementLogs(logs.stream()
                .map(this::convertToSettlementLogVO)
                .collect(Collectors.toList()));

        return vo;
    }

    @Override
    public PayableVO getPayableByInboundId(Long inboundId) {
        Payable payable = payableMapper.selectByInboundId(inboundId);
        if (payable == null || payable.getIsDeleted() == 1) {
            return null;
        }
        return convertToVO(payable);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PayableVO createPayable(PayableCreateDTO dto) {
        log.info("创建应付账款: orderNo={}, supplierId={}", dto.getOrderNo(), dto.getSupplierId());

        // 幂等检查
        if (dto.getInboundId() != null && existsByInboundId(dto.getInboundId())) {
            log.warn("入库单已存在应付账款: inboundId={}", dto.getInboundId());
            throw new BizException(ResultCodeEnum.ALREADY_EXISTS, "该入库单已生成应付账款");
        }

        Payable payable = new Payable();
        BeanUtil.copyProperties(dto, payable);
        payable.setPayableNo(sequenceGenerator.generatePayableNo());
        payable.setPaidAmount(BigDecimal.ZERO);
        payable.setRemainingAmount(dto.getOriginalAmount());
        payable.setDiscountAmount(BigDecimal.ZERO);
        payable.setStatus(PayableStatusEnum.PENDING.getCode());
        payable.setOverdueDays(0);

        // 解析日期
        payable.setBillingDate(LocalDate.parse(dto.getBillingDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        payable.setDueDate(LocalDate.parse(dto.getDueDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        payable.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        payable.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        payableMapper.insert(payable);

        log.info("创建应付账款成功: payableId={}, payableNo={}", payable.getId(), payable.getPayableNo());
        return convertToVO(payable);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustPayable(Long id, PayableAdjustDTO dto) {
        log.info("调整应付账款: payableId={}, adjustAmount={}", id, dto.getAdjustAmount());

        Payable payable = payableMapper.selectById(id);
        if (payable == null || payable.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "应付账款不存在");
        }

        if (payable.getStatus() == PayableStatusEnum.COMPLETED.getCode() ||
            payable.getStatus() == PayableStatusEnum.SETTLED.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "已结清的应付账款不能调整");
        }

        BigDecimal adjustAmount = dto.getAdjustAmount();
        if (dto.getAdjustType() == 2) { // 减少
            adjustAmount = adjustAmount.negate();
        }

        BigDecimal newOriginalAmount = payable.getOriginalAmount().add(adjustAmount);
        if (newOriginalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "调整后金额必须大于0");
        }

        payable.setOriginalAmount(newOriginalAmount);
        payable.setRemainingAmount(newOriginalAmount.subtract(payable.getPaidAmount()));
        payable.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        payableMapper.updateById(payable);

        log.info("调整应付账款成功: payableId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offsetPayable(Long id, PayableOffsetDTO dto) {
        log.info("冲抵应付账款: payableId={}, offsetAmount={}", id, dto.getOffsetAmount());

        Payable payable = payableMapper.selectById(id);
        if (payable == null || payable.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "应付账款不存在");
        }

        if (dto.getOffsetAmount().compareTo(payable.getRemainingAmount()) > 0) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "冲抵金额不能超过剩余金额");
        }

        BigDecimal beforeAmount = payable.getRemainingAmount();
        BigDecimal newRemainingAmount = payable.getRemainingAmount().subtract(dto.getOffsetAmount());

        payable.setPaidAmount(payable.getPaidAmount().add(dto.getOffsetAmount()));
        payable.setRemainingAmount(newRemainingAmount);

        if (newRemainingAmount.compareTo(BigDecimal.ZERO) == 0) {
            payable.setStatus(PayableStatusEnum.SETTLED.getCode());
            payable.setSettledAt(LocalDateTime.now());
        } else {
            payable.setStatus(PayableStatusEnum.PARTIAL.getCode());
        }

        payable.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        payableMapper.updateById(payable);

        // 记录核销日志
        var settlementLog = new com.fmc.erp.finance.entity.SettlementLog();
        settlementLog.setSettlementNo(sequenceGenerator.generateSettlementNo());
        settlementLog.setSettlementType(SettlementTypeEnum.OFFSET_SETTLE.getCode());
        settlementLog.setPayableId(id);
        settlementLog.setSettlementAmount(dto.getOffsetAmount());
        settlementLog.setBeforeAmount(beforeAmount);
        settlementLog.setAfterAmount(newRemainingAmount);
        settlementLog.setSettlementDate(LocalDate.now());
        settlementLog.setRemark(dto.getRemark());
        settlementLog.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        settlementLog.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        settlementLogMapper.insert(settlementLog);

        log.info("冲抵应付账款成功: payableId={}", id);
    }

    @Override
    public PayableStatisticsVO getPayableStatistics(Long supplierId, String startDate, String endDate) {
        // TODO: 实现统计查询
        return new PayableStatisticsVO();
    }

    @Override
    public PayableSummaryVO getSupplierPayableSummary(Long supplierId) {
        PayableSummaryVO vo = new PayableSummaryVO();
        vo.setSupplierId(supplierId);

        BigDecimal totalPayable = payableMapper.selectTotalPayableBySupplierId(supplierId);
        BigDecimal totalPaid = payableMapper.selectTotalPaidBySupplierId(supplierId);
        BigDecimal overdueAmount = payableMapper.selectOverdueAmountBySupplierId(supplierId);

        vo.setTotalPayableAmount(totalPayable != null ? totalPayable : BigDecimal.ZERO);
        vo.setTotalPaidAmount(totalPaid != null ? totalPaid : BigDecimal.ZERO);
        vo.setTotalRemainingAmount(vo.getTotalPayableAmount().subtract(vo.getTotalPaidAmount()));
        vo.setOverdueAmount(overdueAmount != null ? overdueAmount : BigDecimal.ZERO);

        return vo;
    }

    @Override
    public boolean existsByInboundId(Long inboundId) {
        return payableMapper.selectByInboundId(inboundId) != null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOverduePayables() {
        log.info("执行应付账款逾期检查");

        LocalDate today = LocalDate.now();
        List<Payable> unsettledPayables = payableMapper.selectUnsettledPayables();

        int overdueCount = 0;
        for (Payable payable : unsettledPayables) {
            if (payable.getDueDate().isBefore(today)) {
                int overdueDays = (int) ChronoUnit.DAYS.between(payable.getDueDate(), today);
                payable.setOverdueDays(overdueDays);
                payable.setStatus(PayableStatusEnum.OVERDUE.getCode());
                payable.setUpdatedBy(-1L); // 系统操作
                payableMapper.updateById(payable);
                overdueCount++;
            }
        }

        log.info("应付账款逾期检查完成: 发现{}笔逾期", overdueCount);
    }

    private PayableVO convertToVO(Payable payable) {
        PayableVO vo = new PayableVO();
        BeanUtil.copyProperties(payable, vo);
        vo.setId(String.valueOf(payable.getId()));

        // 设置应付类型名称
        for (PayableTypeEnum typeEnum : PayableTypeEnum.values()) {
            if (typeEnum.getCode() == payable.getPayableType()) {
                vo.setPayableTypeName(typeEnum.getDesc());
                break;
            }
        }

        // 设置状态名称
        for (PayableStatusEnum statusEnum : PayableStatusEnum.values()) {
            if (statusEnum.getCode() == payable.getStatus()) {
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
