package com.fmc.erp.finance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.finance.dto.ReceiptCreateDTO;
import com.fmc.erp.finance.dto.ReceiptItemDTO;
import com.fmc.erp.finance.dto.ReceiptQueryDTO;
import com.fmc.erp.finance.dto.ReceiptSettleDTO;
import com.fmc.erp.finance.entity.Receivable;
import com.fmc.erp.finance.entity.Receipt;
import com.fmc.erp.finance.enums.ReceivableStatusEnum;
import com.fmc.erp.finance.enums.ReceiptMethodEnum;
import com.fmc.erp.finance.enums.ReceiptStatusEnum;
import com.fmc.erp.finance.enums.ReceiptTypeEnum;
import com.fmc.erp.finance.mapper.ReceivableMapper;
import com.fmc.erp.finance.mapper.ReceiptMapper;
import com.fmc.erp.finance.service.IReceiptService;
import com.fmc.erp.finance.service.ISettlementService;
import com.fmc.erp.finance.util.SequenceGenerator;
import com.fmc.erp.finance.vo.ReceiptVO;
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
 * 收款单服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReceiptServiceImpl implements IReceiptService {

    private final ReceiptMapper receiptMapper;
    private final ReceivableMapper receivableMapper;
    private final SequenceGenerator sequenceGenerator;
    private final ISettlementService settlementService;

    @Override
    public PageResult<ReceiptVO> pageReceipts(ReceiptQueryDTO dto) {
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : 1;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : 10;
        Page<Receipt> page = new Page<>(pageNum, pageSize);

        var resultPage = receiptMapper.selectReceiptPage(
                page,
                dto.getCustomerId(),
                dto.getStatus(),
                dto.getReceiptType(),
                dto.getReceiptMethod(),
                dto.getStartDate(),
                dto.getEndDate(),
                dto.getKeyword()
        );

        List<ReceiptVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, resultPage.getTotal(), resultPage.getSize(), resultPage.getCurrent());
    }

    @Override
    public ReceiptVO getReceiptById(Long id) {
        Receipt receipt = receiptMapper.selectById(id);
        if (receipt == null || receipt.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "收款单不存在");
        }
        return convertToVO(receipt);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReceiptVO createReceipt(ReceiptCreateDTO dto) {
        log.info("创建收款单: customerId={}, amount={}", dto.getCustomerId(), dto.getTotalAmount());

        Receipt receipt = new Receipt();
        BeanUtil.copyProperties(dto, receipt);
        receipt.setReceiptNo(sequenceGenerator.generateReceiptNo());
        receipt.setSettledAmount(BigDecimal.ZERO);
        receipt.setUnsettledAmount(dto.getTotalAmount());
        receipt.setStatus(ReceiptStatusEnum.PENDING_REVIEW.getCode());

        // 解析日期
        receipt.setReceiptDate(LocalDate.parse(dto.getReceiptDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        receipt.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        receipt.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        receiptMapper.insert(receipt);

        // 如果有核销明细，直接核销
        if (!CollectionUtils.isEmpty(dto.getItems())) {
            settleReceivablesInternal(receipt, dto.getItems());
        }

        log.info("创建收款单成功: receiptId={}, receiptNo={}", receipt.getId(), receipt.getReceiptNo());
        return convertToVO(receipt);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReceipt(Long id, ReceiptCreateDTO dto) {
        log.info("更新收款单: receiptId={}", id);

        Receipt receipt = receiptMapper.selectById(id);
        if (receipt == null || receipt.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "收款单不存在");
        }

        if (receipt.getStatus() != ReceiptStatusEnum.PENDING_REVIEW.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有待审核状态的收款单可以修改");
        }

        BeanUtil.copyProperties(dto, receipt);
        receipt.setUnsettledAmount(dto.getTotalAmount().subtract(receipt.getSettledAmount()));
        receipt.setReceiptDate(LocalDate.parse(dto.getReceiptDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        receipt.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        receiptMapper.updateById(receipt);

        log.info("更新收款单成功: receiptId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReceipt(Long id) {
        log.info("删除收款单: receiptId={}", id);

        Receipt receipt = receiptMapper.selectById(id);
        if (receipt == null || receipt.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "收款单不存在");
        }

        if (receipt.getStatus() != ReceiptStatusEnum.PENDING_REVIEW.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有待审核状态的收款单可以删除");
        }

        receipt.setIsDeleted(1);
        receipt.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        receiptMapper.updateById(receipt);

        log.info("删除收款单成功: receiptId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveReceipt(Long id) {
        log.info("审核收款单: receiptId={}", id);

        Receipt receipt = receiptMapper.selectById(id);
        if (receipt == null || receipt.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "收款单不存在");
        }

        if (receipt.getStatus() != ReceiptStatusEnum.PENDING_REVIEW.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有待审核状态的收款单可以审核");
        }

        receipt.setStatus(ReceiptStatusEnum.APPROVED.getCode());
        receipt.setApprovedAt(LocalDateTime.now());
        receipt.setApprovedBy(SecurityUtil.getCurrentUserId());
        receipt.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        receiptMapper.updateById(receipt);

        log.info("审核收款单成功: receiptId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectReceipt(Long id) {
        log.info("驳回收款单: receiptId={}", id);

        Receipt receipt = receiptMapper.selectById(id);
        if (receipt == null || receipt.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "收款单不存在");
        }

        if (receipt.getStatus() != ReceiptStatusEnum.PENDING_REVIEW.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有待审核状态的收款单可以驳回");
        }

        // 驳回后回到待审核状态，可以重新编辑
        receipt.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        receiptMapper.updateById(receipt);

        log.info("驳回收款单成功: receiptId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleReceivables(Long id, ReceiptSettleDTO dto) {
        log.info("核销应收账款: receiptId={}", id);

        Receipt receipt = receiptMapper.selectById(id);
        if (receipt == null || receipt.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "收款单不存在");
        }

        if (receipt.getStatus() != ReceiptStatusEnum.APPROVED.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有已审核状态的收款单可以核销");
        }

        settleReceivablesInternal(receipt, dto.getItems());

        // 更新收款单状态
        if (receipt.getUnsettledAmount().compareTo(BigDecimal.ZERO) == 0) {
            receipt.setStatus(ReceiptStatusEnum.SETTLED.getCode());
            receipt.setSettledAt(LocalDateTime.now());
        }
        receipt.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        receiptMapper.updateById(receipt);

        log.info("核销应收账款成功: receiptId={}", id);
    }

    private void settleReceivablesInternal(Receipt receipt, List<ReceiptItemDTO> items) {
        BigDecimal totalSettleAmount = BigDecimal.ZERO;

        for (ReceiptItemDTO item : items) {
            Receivable receivable = receivableMapper.selectById(item.getReceivableId());
            if (receivable == null || receivable.getIsDeleted() == 1) {
                throw new BizException(ResultCodeEnum.NOT_FOUND, "应收账款不存在: " + item.getReceivableId());
            }

            // 校验核销金额
            if (item.getSettlementAmount().compareTo(receivable.getRemainingAmount()) > 0) {
                throw new BizException(ResultCodeEnum.PARAM_ERROR,
                        String.format("核销金额不能超过应收剩余金额，应收编号：%s", receivable.getReceivableNo()));
            }

            BigDecimal beforeAmount = receivable.getRemainingAmount();
            BigDecimal discountAmount = item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO;

            // 更新应收账款
            receivable.setReceivedAmount(receivable.getReceivedAmount().add(item.getSettlementAmount()));
            receivable.setRemainingAmount(receivable.getRemainingAmount().subtract(item.getSettlementAmount()));
            receivable.setDiscountAmount(receivable.getDiscountAmount().add(discountAmount));

            if (receivable.getRemainingAmount().compareTo(BigDecimal.ZERO) == 0) {
                receivable.setStatus(ReceivableStatusEnum.COMPLETED.getCode());
                receivable.setSettledAt(LocalDateTime.now());
            } else {
                receivable.setStatus(ReceivableStatusEnum.PARTIAL.getCode());
            }
            receivable.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
            receivableMapper.updateById(receivable);

            // 记录核销日志
            settlementService.recordReceiptSettlement(
                    receivable.getId(),
                    receipt.getId(),
                    item.getSettlementAmount(),
                    beforeAmount,
                    receivable.getRemainingAmount(),
                    null
            );

            totalSettleAmount = totalSettleAmount.add(item.getSettlementAmount());
        }

        // 更新收款单核销金额
        receipt.setSettledAmount(receipt.getSettledAmount().add(totalSettleAmount));
        receipt.setUnsettledAmount(receipt.getTotalAmount().subtract(receipt.getSettledAmount()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReceipt(Long id) {
        log.info("取消收款单: receiptId={}", id);

        Receipt receipt = receiptMapper.selectById(id);
        if (receipt == null || receipt.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "收款单不存在");
        }

        if (receipt.getStatus() == ReceiptStatusEnum.SETTLED.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "已核销的收款单不能取消");
        }

        receipt.setStatus(ReceiptStatusEnum.CANCELLED.getCode());
        receipt.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        receiptMapper.updateById(receipt);

        log.info("取消收款单成功: receiptId={}", id);
    }

    private ReceiptVO convertToVO(Receipt receipt) {
        ReceiptVO vo = new ReceiptVO();
        BeanUtil.copyProperties(receipt, vo);
        vo.setId(String.valueOf(receipt.getId()));

        // 设置收款类型名称
        for (ReceiptTypeEnum typeEnum : ReceiptTypeEnum.values()) {
            if (typeEnum.getCode() == receipt.getReceiptType()) {
                vo.setReceiptTypeName(typeEnum.getDesc());
                break;
            }
        }

        // 设置收款方式名称
        for (ReceiptMethodEnum methodEnum : ReceiptMethodEnum.values()) {
            if (methodEnum.getCode() == receipt.getReceiptMethod()) {
                vo.setReceiptMethodName(methodEnum.getDesc());
                break;
            }
        }

        // 设置状态名称
        for (ReceiptStatusEnum statusEnum : ReceiptStatusEnum.values()) {
            if (statusEnum.getCode() == receipt.getStatus()) {
                vo.setStatusName(statusEnum.getDesc());
                break;
            }
        }

        return vo;
    }
}
