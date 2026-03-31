package com.fmc.erp.finance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.finance.dto.VoucherCreateDTO;
import com.fmc.erp.finance.dto.VoucherEntryDTO;
import com.fmc.erp.finance.dto.VoucherQueryDTO;
import com.fmc.erp.finance.entity.Voucher;
import com.fmc.erp.finance.entity.VoucherEntry;
import com.fmc.erp.finance.enums.VoucherStatusEnum;
import com.fmc.erp.finance.enums.VoucherTypeEnum;
import com.fmc.erp.finance.mapper.VoucherEntryMapper;
import com.fmc.erp.finance.mapper.VoucherMapper;
import com.fmc.erp.finance.service.IVoucherService;
import com.fmc.erp.finance.util.SequenceGenerator;
import com.fmc.erp.finance.vo.VoucherDetailVO;
import com.fmc.erp.finance.vo.VoucherEntryVO;
import com.fmc.erp.finance.vo.VoucherVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 凭证服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements IVoucherService {

    private final VoucherMapper voucherMapper;
    private final VoucherEntryMapper voucherEntryMapper;
    private final SequenceGenerator sequenceGenerator;

    @Override
    public PageResult<VoucherVO> pageVouchers(VoucherQueryDTO dto) {
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : 1;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : 10;
        Page<Voucher> page = new Page<>(pageNum, pageSize);

        IPage<Voucher> entityPage = voucherMapper.selectVoucherPage(
                page,
                dto.getVoucherType(),
                dto.getAccountingPeriod(),
                dto.getStartDate(),
                dto.getEndDate(),
                dto.getStatus(),
                dto.getKeyword()
        );

        List<VoucherVO> voList = entityPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, entityPage.getTotal(), entityPage.getSize(), entityPage.getCurrent());
    }

    @Override
    public VoucherDetailVO getVoucherById(Long id) {
        Voucher voucher = voucherMapper.selectById(id);
        if (voucher == null || voucher.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "凭证不存在");
        }

        VoucherDetailVO vo = new VoucherDetailVO();
        BeanUtil.copyProperties(voucher, vo);
        vo.setId(String.valueOf(voucher.getId()));
        setVoucherEnumNames(vo);

        // 查询分录
        List<VoucherEntry> entries = voucherEntryMapper.selectByVoucherId(id);
        List<VoucherEntryVO> entryVOs = entries.stream()
                .map(this::convertEntryToVO)
                .collect(Collectors.toList());
        vo.setEntries(entryVOs);

        return vo;
    }

    @Override
    public VoucherVO getVoucherBySource(String sourceType, Long sourceId) {
        Voucher voucher = voucherMapper.selectBySource(sourceType, sourceId);
        if (voucher == null || voucher.getIsDeleted() == 1) {
            return null;
        }
        return convertToVO(voucher);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VoucherVO createVoucher(VoucherCreateDTO dto) {
        log.info("创建凭证: voucherType={}, sourceNo={}", dto.getVoucherType(), dto.getSourceNo());

        // 校验借贷平衡
        validateVoucherBalance(dto);

        // 计算会计期间
        LocalDate voucherDate = LocalDate.parse(dto.getVoucherDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String accountingPeriod = voucherDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));

        // 计算借贷合计
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (VoucherEntryDTO entry : dto.getEntries()) {
            totalDebit = totalDebit.add(entry.getDebitAmount());
            totalCredit = totalCredit.add(entry.getCreditAmount());
        }

        // 创建凭证
        Voucher voucher = new Voucher();
        voucher.setVoucherNo(sequenceGenerator.generateVoucherNo());
        voucher.setVoucherType(dto.getVoucherType());
        voucher.setVoucherDate(voucherDate);
        voucher.setAccountingPeriod(accountingPeriod);
        voucher.setSourceType(dto.getSourceType());
        voucher.setSourceId(dto.getSourceId());
        voucher.setSourceNo(dto.getSourceNo());
        voucher.setTotalDebit(totalDebit);
        voucher.setTotalCredit(totalCredit);
        voucher.setEntryCount(dto.getEntries().size());
        voucher.setStatus(VoucherStatusEnum.PENDING_REVIEW.getCode());
        voucher.setDescription(dto.getDescription());
        voucher.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        voucher.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        voucherMapper.insert(voucher);

        // 创建分录
        int entryNo = 1;
        for (VoucherEntryDTO entryDTO : dto.getEntries()) {
            VoucherEntry entry = new VoucherEntry();
            entry.setVoucherId(voucher.getId());
            entry.setVoucherNo(voucher.getVoucherNo());
            entry.setEntryNo(entryNo++);
            entry.setAccountCode(entryDTO.getAccountCode());
            entry.setAccountName(entryDTO.getAccountName());
            entry.setDebitAmount(entryDTO.getDebitAmount());
            entry.setCreditAmount(entryDTO.getCreditAmount());
            entry.setCustomerId(entryDTO.getCustomerId());
            entry.setSupplierId(entryDTO.getSupplierId());
            entry.setDescription(entryDTO.getDescription());
            entry.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
            entry.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
            voucherEntryMapper.insert(entry);
        }

        log.info("创建凭证成功: voucherId={}, voucherNo={}", voucher.getId(), voucher.getVoucherNo());
        return convertToVO(voucher);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<VoucherVO> batchCreateVouchers(List<VoucherCreateDTO> dtoList) {
        List<VoucherVO> result = new ArrayList<>();
        for (VoucherCreateDTO dto : dtoList) {
            result.add(createVoucher(dto));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveVoucher(Long id) {
        log.info("审核凭证: voucherId={}", id);

        Voucher voucher = voucherMapper.selectById(id);
        if (voucher == null || voucher.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "凭证不存在");
        }

        if (voucher.getStatus() != VoucherStatusEnum.PENDING_REVIEW.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有待审核状态的凭证可以审核");
        }

        voucher.setStatus(VoucherStatusEnum.APPROVED.getCode());
        voucher.setApprovedAt(LocalDateTime.now());
        voucher.setApprovedBy(SecurityUtil.getCurrentUserId());
        voucher.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        voucherMapper.updateById(voucher);

        log.info("审核凭证成功: voucherId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void postVoucher(Long id) {
        log.info("过账凭证: voucherId={}", id);

        Voucher voucher = voucherMapper.selectById(id);
        if (voucher == null || voucher.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "凭证不存在");
        }

        if (voucher.getStatus() != VoucherStatusEnum.APPROVED.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有已审核状态的凭证可以过账");
        }

        voucher.setStatus(VoucherStatusEnum.POSTED.getCode());
        voucher.setPostedAt(LocalDateTime.now());
        voucher.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        voucherMapper.updateById(voucher);

        log.info("过账凭证成功: voucherId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void voidVoucher(Long id, String reason) {
        log.info("作废凭证: voucherId={}, reason={}", id, reason);

        Voucher voucher = voucherMapper.selectById(id);
        if (voucher == null || voucher.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "凭证不存在");
        }

        if (voucher.getStatus() == VoucherStatusEnum.VOIDED.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "凭证已作废");
        }

        voucher.setStatus(VoucherStatusEnum.VOIDED.getCode());
        voucher.setVoidedAt(LocalDateTime.now());
        voucher.setVoidedBy(SecurityUtil.getCurrentUserId());
        voucher.setVoidReason(reason);
        voucher.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        voucherMapper.updateById(voucher);

        log.info("作废凭证成功: voucherId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteVoucher(Long id) {
        log.info("删除凭证: voucherId={}", id);

        Voucher voucher = voucherMapper.selectById(id);
        if (voucher == null || voucher.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "凭证不存在");
        }

        if (voucher.getStatus() != VoucherStatusEnum.PENDING_REVIEW.getCode()) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "只有待审核状态的凭证可以删除");
        }

        // 删除分录
        voucherEntryMapper.deleteByVoucherId(id);

        // 删除凭证
        voucher.setIsDeleted(1);
        voucher.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        voucherMapper.updateById(voucher);

        log.info("删除凭证成功: voucherId={}", id);
    }

    private void validateVoucherBalance(VoucherCreateDTO dto) {
        if (CollectionUtils.isEmpty(dto.getEntries())) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "凭证分录不能为空");
        }

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        for (VoucherEntryDTO entry : dto.getEntries()) {
            totalDebit = totalDebit.add(entry.getDebitAmount());
            totalCredit = totalCredit.add(entry.getCreditAmount());
        }

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR,
                    String.format("凭证借贷不平衡，借方合计：%.2f，贷方合计：%.2f", totalDebit, totalCredit));
        }

        if (totalDebit.compareTo(BigDecimal.ZERO) == 0) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "凭证金额不能为0");
        }
    }

    private VoucherVO convertToVO(Voucher voucher) {
        VoucherVO vo = new VoucherVO();
        BeanUtil.copyProperties(voucher, vo);
        vo.setId(String.valueOf(voucher.getId()));
        setVoucherEnumNames(vo);
        return vo;
    }

    private void setVoucherEnumNames(VoucherVO vo) {
        // 设置凭证类型名称
        for (VoucherTypeEnum typeEnum : VoucherTypeEnum.values()) {
            if (typeEnum.getCode() == vo.getVoucherType()) {
                vo.setVoucherTypeName(typeEnum.getDesc());
                break;
            }
        }

        // 设置状态名称
        for (VoucherStatusEnum statusEnum : VoucherStatusEnum.values()) {
            if (statusEnum.getCode() == vo.getStatus()) {
                vo.setStatusName(statusEnum.getDesc());
                break;
            }
        }
    }

    private VoucherEntryVO convertEntryToVO(VoucherEntry entry) {
        VoucherEntryVO vo = new VoucherEntryVO();
        BeanUtil.copyProperties(entry, vo);
        vo.setId(String.valueOf(entry.getId()));
        return vo;
    }
}
