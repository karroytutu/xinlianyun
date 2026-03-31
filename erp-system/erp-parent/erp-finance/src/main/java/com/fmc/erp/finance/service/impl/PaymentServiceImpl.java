package com.fmc.erp.finance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.finance.dto.PaymentCreateDTO;
import com.fmc.erp.finance.dto.PaymentItemDTO;
import com.fmc.erp.finance.dto.PaymentPayDTO;
import com.fmc.erp.finance.dto.PaymentQueryDTO;
import com.fmc.erp.finance.dto.PaymentSettleDTO;
import com.fmc.erp.finance.entity.Payable;
import com.fmc.erp.finance.entity.Payment;
import com.fmc.erp.finance.enums.PayableStatusEnum;
import com.fmc.erp.finance.enums.PaymentMethodEnum;
import com.fmc.erp.finance.enums.PaymentStatusEnum;
import com.fmc.erp.finance.enums.PaymentTypeEnum;
import com.fmc.erp.finance.mapper.PayableMapper;
import com.fmc.erp.finance.mapper.PaymentMapper;
import com.fmc.erp.finance.service.IPaymentService;
import com.fmc.erp.finance.service.ISettlementService;
import com.fmc.erp.finance.util.SequenceGenerator;
import com.fmc.erp.finance.vo.PaymentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 付款单服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements IPaymentService {

    private final PaymentMapper paymentMapper;
    private final PayableMapper payableMapper;
    private final SequenceGenerator sequenceGenerator;
    private final ISettlementService settlementService;

    @Override
    public PageResult<PaymentVO> pagePayments(PaymentQueryDTO dto) {
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : 1;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : 10;
        Page<Payment> page = new Page<>(pageNum, pageSize);

        var resultPage = paymentMapper.selectPaymentPage(
                page,
                dto.getSupplierId(),
                dto.getStatus(),
                dto.getPaymentType(),
                dto.getPaymentMethod(),
                dto.getStartDate(),
                dto.getEndDate(),
                dto.getKeyword()
        );

        List<PaymentVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, resultPage.getTotal(), resultPage.getSize(), resultPage.getCurrent());
    }

    @Override
    public PaymentVO getPaymentById(Long id) {
        Payment payment = paymentMapper.selectById(id);
        if (payment == null || payment.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "付款单不存在");
        }
        return convertToVO(payment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentVO createPayment(PaymentCreateDTO dto) {
        log.info("创建付款单: supplierId={}, amount={}", dto.getSupplierId(), dto.getTotalAmount());

        Payment payment = new Payment();
        BeanUtil.copyProperties(dto, payment);
        payment.setPaymentNo(sequenceGenerator.generatePaymentNo());
        payment.setSettledAmount(BigDecimal.ZERO);
        payment.setUnsettledAmount(dto.getTotalAmount());
        payment.setStatus(PaymentStatusEnum.DRAFT.getCode());

        payment.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        payment.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        paymentMapper.insert(payment);

        log.info("创建付款单成功: paymentId={}, paymentNo={}", payment.getId(), payment.getPaymentNo());
        return convertToVO(payment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePayment(Long id, PaymentCreateDTO dto) {
        log.info("更新付款单: paymentId={}", id);

        Payment payment = paymentMapper.selectById(id);
        if (payment == null || payment.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "付款单不存在");
        }

        if (payment.getStatus() != PaymentStatusEnum.DRAFT.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有草稿状态的付款单可以修改");
        }

        BeanUtil.copyProperties(dto, payment);
        payment.setUnsettledAmount(dto.getTotalAmount().subtract(payment.getSettledAmount()));
        payment.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        paymentMapper.updateById(payment);

        log.info("更新付款单成功: paymentId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePayment(Long id) {
        log.info("删除付款单: paymentId={}", id);

        Payment payment = paymentMapper.selectById(id);
        if (payment == null || payment.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "付款单不存在");
        }

        if (payment.getStatus() != PaymentStatusEnum.DRAFT.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有草稿状态的付款单可以删除");
        }

        payment.setIsDeleted(1);
        payment.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        paymentMapper.updateById(payment);

        log.info("删除付款单成功: paymentId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitPayment(Long id) {
        log.info("提交付款单: paymentId={}", id);

        Payment payment = paymentMapper.selectById(id);
        if (payment == null || payment.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "付款单不存在");
        }

        if (payment.getStatus() != PaymentStatusEnum.DRAFT.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有草稿状态的付款单可以提交");
        }

        payment.setStatus(PaymentStatusEnum.PENDING_APPROVAL.getCode());
        payment.setSubmittedAt(LocalDateTime.now());
        payment.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        paymentMapper.updateById(payment);

        log.info("提交付款单成功: paymentId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approvePayment(Long id) {
        log.info("审批付款单: paymentId={}", id);

        Payment payment = paymentMapper.selectById(id);
        if (payment == null || payment.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "付款单不存在");
        }

        if (payment.getStatus() != PaymentStatusEnum.PENDING_APPROVAL.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有待审批状态的付款单可以审批");
        }

        payment.setStatus(PaymentStatusEnum.APPROVED.getCode());
        payment.setApprovedAt(LocalDateTime.now());
        payment.setApprovedBy(SecurityUtil.getCurrentUserId());
        payment.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        paymentMapper.updateById(payment);

        log.info("审批付款单成功: paymentId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectPayment(Long id) {
        log.info("驳回付款单: paymentId={}", id);

        Payment payment = paymentMapper.selectById(id);
        if (payment == null || payment.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "付款单不存在");
        }

        if (payment.getStatus() != PaymentStatusEnum.PENDING_APPROVAL.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有待审批状态的付款单可以驳回");
        }

        payment.setStatus(PaymentStatusEnum.DRAFT.getCode());
        payment.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        paymentMapper.updateById(payment);

        log.info("驳回付款单成功: paymentId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payPayment(Long id, PaymentPayDTO dto) {
        log.info("确认付款: paymentId={}", id);

        Payment payment = paymentMapper.selectById(id);
        if (payment == null || payment.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "付款单不存在");
        }

        if (payment.getStatus() != PaymentStatusEnum.APPROVED.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有已审批状态的付款单可以付款");
        }

        payment.setStatus(PaymentStatusEnum.PAID.getCode());
        payment.setPaymentDate(LocalDate.parse(dto.getPaymentDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        payment.setAccountId(dto.getAccountId());
        payment.setPaidAt(LocalDateTime.now());
        payment.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        paymentMapper.updateById(payment);

        log.info("确认付款成功: paymentId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settlePayables(Long id, PaymentSettleDTO dto) {
        log.info("核销应付账款: paymentId={}", id);

        Payment payment = paymentMapper.selectById(id);
        if (payment == null || payment.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "付款单不存在");
        }

        if (payment.getStatus() != PaymentStatusEnum.PAID.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有已付款状态的付款单可以核销");
        }

        settlePayablesInternal(payment, dto.getItems());

        // 更新付款单状态
        if (payment.getUnsettledAmount().compareTo(BigDecimal.ZERO) == 0) {
            payment.setStatus(PaymentStatusEnum.SETTLED.getCode());
            payment.setSettledAt(LocalDateTime.now());
        }
        payment.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        paymentMapper.updateById(payment);

        log.info("核销应付账款成功: paymentId={}", id);
    }

    private void settlePayablesInternal(Payment payment, List<PaymentItemDTO> items) {
        BigDecimal totalSettleAmount = BigDecimal.ZERO;

        for (PaymentItemDTO item : items) {
            Payable payable = payableMapper.selectById(item.getPayableId());
            if (payable == null || payable.getIsDeleted() == 1) {
                throw new BizException(ResultCodeEnum.NOT_FOUND, "应付账款不存在: " + item.getPayableId());
            }

            // 校验核销金额
            if (item.getSettlementAmount().compareTo(payable.getRemainingAmount()) > 0) {
                throw new BizException(ResultCodeEnum.PARAM_ERROR,
                        String.format("核销金额不能超过应付剩余金额，应付编号：%s", payable.getPayableNo()));
            }

            BigDecimal beforeAmount = payable.getRemainingAmount();
            BigDecimal discountAmount = item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO;

            // 更新应付账款
            payable.setPaidAmount(payable.getPaidAmount().add(item.getSettlementAmount()));
            payable.setRemainingAmount(payable.getRemainingAmount().subtract(item.getSettlementAmount()));
            payable.setDiscountAmount(payable.getDiscountAmount().add(discountAmount));

            if (payable.getRemainingAmount().compareTo(BigDecimal.ZERO) == 0) {
                payable.setStatus(PayableStatusEnum.COMPLETED.getCode());
                payable.setSettledAt(LocalDateTime.now());
            } else {
                payable.setStatus(PayableStatusEnum.PARTIAL.getCode());
            }
            payable.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
            payableMapper.updateById(payable);

            // 记录核销日志
            settlementService.recordPaymentSettlement(
                    payable.getId(),
                    payment.getId(),
                    item.getSettlementAmount(),
                    beforeAmount,
                    payable.getRemainingAmount(),
                    null
            );

            totalSettleAmount = totalSettleAmount.add(item.getSettlementAmount());
        }

        // 更新付款单核销金额
        payment.setSettledAmount(payment.getSettledAmount().add(totalSettleAmount));
        payment.setUnsettledAmount(payment.getTotalAmount().subtract(payment.getSettledAmount()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPayment(Long id) {
        log.info("取消付款单: paymentId={}", id);

        Payment payment = paymentMapper.selectById(id);
        if (payment == null || payment.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "付款单不存在");
        }

        if (payment.getStatus() == PaymentStatusEnum.SETTLED.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "已核销的付款单不能取消");
        }

        payment.setStatus(PaymentStatusEnum.CANCELLED.getCode());
        payment.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        paymentMapper.updateById(payment);

        log.info("取消付款单成功: paymentId={}", id);
    }

    private PaymentVO convertToVO(Payment payment) {
        PaymentVO vo = new PaymentVO();
        BeanUtil.copyProperties(payment, vo);
        vo.setId(String.valueOf(payment.getId()));

        // 设置付款类型名称
        for (PaymentTypeEnum typeEnum : PaymentTypeEnum.values()) {
            if (typeEnum.getCode() == payment.getPaymentType()) {
                vo.setPaymentTypeName(typeEnum.getDesc());
                break;
            }
        }

        // 设置付款方式名称
        for (PaymentMethodEnum methodEnum : PaymentMethodEnum.values()) {
            if (methodEnum.getCode() == payment.getPaymentMethod()) {
                vo.setPaymentMethodName(methodEnum.getDesc());
                break;
            }
        }

        // 设置状态名称
        for (PaymentStatusEnum statusEnum : PaymentStatusEnum.values()) {
            if (statusEnum.getCode() == payment.getStatus()) {
                vo.setStatusName(statusEnum.getDesc());
                break;
            }
        }

        return vo;
    }
}
