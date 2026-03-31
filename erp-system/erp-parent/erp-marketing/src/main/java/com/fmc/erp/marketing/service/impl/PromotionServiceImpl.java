package com.fmc.erp.marketing.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.marketing.dto.PromotionApproveDTO;
import com.fmc.erp.marketing.dto.PromotionCreateDTO;
import com.fmc.erp.marketing.dto.PromotionUpdateDTO;
import com.fmc.erp.marketing.entity.Promotion;
import com.fmc.erp.marketing.enums.PromotionStatusEnum;
import com.fmc.erp.marketing.enums.PromotionTypeEnum;
import com.fmc.erp.marketing.mapper.PromotionMapper;
import com.fmc.erp.marketing.service.IPromotionService;
import com.fmc.erp.marketing.vo.PromotionDetailVO;
import com.fmc.erp.marketing.vo.PromotionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements IPromotionService {

    private final PromotionMapper promotionMapper;

    @Override
    public PageResult<PromotionVO> pagePromotions(String promotionNo, String promotionName,
                                                   String promotionType, String status,
                                                   LocalDateTime startTimeBegin, LocalDateTime startTimeEnd,
                                                   Long activityId, Integer page, Integer size) {
        Page<Promotion> pageParam = new Page<>(page, size);
        Page<Promotion> result = (Page<Promotion>) promotionMapper.selectPromotionPage(
                pageParam, promotionNo, promotionName, promotionType, status,
                startTimeBegin, startTimeEnd, activityId);

        List<PromotionVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PromotionDetailVO getPromotionById(Long id) {
        Promotion promotion = promotionMapper.selectById(id);
        if (promotion == null) {
            throw new BizException(600101, "促销方案不存在");
        }
        return convertToDetailVO(promotion);
    }

    @Override
    @Transactional
    public PromotionVO createPromotion(PromotionCreateDTO dto) {
        Promotion promotion = new Promotion();
        BeanUtils.copyProperties(dto, promotion);
        promotion.setPromotionNo(generatePromotionNo());
        promotion.setStatus(PromotionStatusEnum.DRAFT.getCode());
        promotion.setUsedCount(0);
        promotionMapper.insert(promotion);
        log.info("创建促销方案成功，promotionNo: {}", promotion.getPromotionNo());
        return convertToVO(promotion);
    }

    @Override
    @Transactional
    public PromotionVO updatePromotion(Long id, PromotionUpdateDTO dto) {
        Promotion promotion = promotionMapper.selectById(id);
        if (promotion == null) {
            throw new BizException(600101, "促销方案不存在");
        }
        if (!PromotionStatusEnum.DRAFT.getCode().equals(promotion.getStatus())
                && !PromotionStatusEnum.REJECTED.getCode().equals(promotion.getStatus())) {
            throw new BizException(600102, "只有草稿或已驳回状态的促销方案可以修改");
        }
        BeanUtils.copyProperties(dto, promotion, "id");
        promotion.setId(id);
        promotionMapper.updateById(promotion);
        return convertToVO(promotion);
    }

    @Override
    @Transactional
    public void deletePromotion(Long id) {
        Promotion promotion = promotionMapper.selectById(id);
        if (promotion == null) {
            throw new BizException(600101, "促销方案不存在");
        }
        if (!PromotionStatusEnum.DRAFT.getCode().equals(promotion.getStatus())) {
            throw new BizException(600102, "只有草稿状态的促销方案可以删除");
        }
        promotionMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void submitForApproval(Long id) {
        Promotion promotion = promotionMapper.selectById(id);
        if (promotion == null) {
            throw new BizException(600101, "促销方案不存在");
        }
        if (!PromotionStatusEnum.DRAFT.getCode().equals(promotion.getStatus())
                && !PromotionStatusEnum.REJECTED.getCode().equals(promotion.getStatus())) {
            throw new BizException(600102, "当前状态不允许提交审批");
        }
        promotion.setStatus(PromotionStatusEnum.PENDING.getCode());
        promotionMapper.updateById(promotion);
    }

    @Override
    @Transactional
    public void approvePromotion(Long id, PromotionApproveDTO dto) {
        Promotion promotion = promotionMapper.selectById(id);
        if (promotion == null) {
            throw new BizException(600101, "促销方案不存在");
        }
        if (!PromotionStatusEnum.PENDING.getCode().equals(promotion.getStatus())) {
            throw new BizException(600102, "只有待审批状态的促销方案可以审批");
        }
        if (dto.getApproved()) {
            promotion.setStatus(PromotionStatusEnum.APPROVED.getCode());
            promotion.setApprovedAt(LocalDateTime.now());
        } else {
            promotion.setStatus(PromotionStatusEnum.REJECTED.getCode());
        }
        promotionMapper.updateById(promotion);
    }

    @Override
    @Transactional
    public void activatePromotion(Long id) {
        Promotion promotion = promotionMapper.selectById(id);
        if (promotion == null) {
            throw new BizException(600101, "促销方案不存在");
        }
        if (!PromotionStatusEnum.APPROVED.getCode().equals(promotion.getStatus())) {
            throw new BizException(600102, "只有已审批状态的促销方案可以激活");
        }
        promotion.setStatus(PromotionStatusEnum.ACTIVE.getCode());
        promotionMapper.updateById(promotion);
    }

    @Override
    @Transactional
    public void suspendPromotion(Long id, String remark) {
        Promotion promotion = promotionMapper.selectById(id);
        if (promotion == null) {
            throw new BizException(600101, "促销方案不存在");
        }
        if (!PromotionStatusEnum.ACTIVE.getCode().equals(promotion.getStatus())) {
            throw new BizException(600102, "只有生效中的促销方案可以暂停");
        }
        promotion.setStatus(PromotionStatusEnum.SUSPENDED.getCode());
        promotion.setRemark(remark);
        promotionMapper.updateById(promotion);
    }

    @Override
    @Transactional
    public void finishPromotion(Long id) {
        Promotion promotion = promotionMapper.selectById(id);
        if (promotion == null) {
            throw new BizException(600101, "促销方案不存在");
        }
        promotion.setStatus(PromotionStatusEnum.FINISHED.getCode());
        promotionMapper.updateById(promotion);
    }

    @Override
    public List<Promotion> getActivePromotions(Long warehouseId, Long customerId, List<Long> productIds) {
        return promotionMapper.selectActivePromotions(warehouseId, customerId, productIds);
    }

    private String generatePromotionNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String seq = String.format("%04d", (int) (Math.random() * 10000));
        return "PROM" + date + seq;
    }

    private PromotionVO convertToVO(Promotion promotion) {
        PromotionVO vo = new PromotionVO();
        BeanUtils.copyProperties(promotion, vo);
        PromotionTypeEnum typeEnum = PromotionTypeEnum.fromCode(promotion.getPromotionType());
        if (typeEnum != null) {
            vo.setPromotionTypeDesc(typeEnum.getDesc());
        }
        PromotionStatusEnum statusEnum = PromotionStatusEnum.fromCode(promotion.getStatus());
        if (statusEnum != null) {
            vo.setStatusDesc(statusEnum.getDesc());
        }
        return vo;
    }

    private PromotionDetailVO convertToDetailVO(Promotion promotion) {
        PromotionDetailVO vo = new PromotionDetailVO();
        BeanUtils.copyProperties(promotion, vo);
        PromotionTypeEnum typeEnum = PromotionTypeEnum.fromCode(promotion.getPromotionType());
        if (typeEnum != null) {
            vo.setPromotionTypeDesc(typeEnum.getDesc());
        }
        PromotionStatusEnum statusEnum = PromotionStatusEnum.fromCode(promotion.getStatus());
        if (statusEnum != null) {
            vo.setStatusDesc(statusEnum.getDesc());
        }
        return vo;
    }
}
