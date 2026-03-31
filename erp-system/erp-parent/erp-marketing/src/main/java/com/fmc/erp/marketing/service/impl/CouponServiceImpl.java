package com.fmc.erp.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.marketing.dto.CouponCreateDTO;
import com.fmc.erp.marketing.dto.CouponIssueDTO;
import com.fmc.erp.marketing.dto.CouponVerifyDTO;
import com.fmc.erp.marketing.entity.Coupon;
import com.fmc.erp.marketing.entity.CouponRecord;
import com.fmc.erp.marketing.enums.CouponRecordStatusEnum;
import com.fmc.erp.marketing.enums.CouponStatusEnum;
import com.fmc.erp.marketing.enums.CouponTypeEnum;
import com.fmc.erp.marketing.mapper.CouponMapper;
import com.fmc.erp.marketing.mapper.CouponRecordMapper;
import com.fmc.erp.marketing.service.ICouponService;
import com.fmc.erp.marketing.vo.CouponDetailVO;
import com.fmc.erp.marketing.vo.CouponRecordVO;
import com.fmc.erp.marketing.vo.CouponVerifyResultVO;
import com.fmc.erp.marketing.vo.CouponVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements ICouponService {

    private final CouponMapper couponMapper;
    private final CouponRecordMapper couponRecordMapper;

    @Override
    public PageResult<CouponVO> pageCoupons(String couponNo, String couponName,
                                            String couponType, String status,
                                            Long activityId, Integer page, Integer size) {
        Page<Coupon> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Coupon::getIsDeleted, 0);
        
        if (couponNo != null && !couponNo.isEmpty()) {
            wrapper.like(Coupon::getCouponNo, couponNo);
        }
        if (couponName != null && !couponName.isEmpty()) {
            wrapper.like(Coupon::getCouponName, couponName);
        }
        if (couponType != null && !couponType.isEmpty()) {
            wrapper.eq(Coupon::getCouponType, couponType);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Coupon::getStatus, status);
        }
        if (activityId != null) {
            wrapper.eq(Coupon::getActivityId, activityId);
        }
        wrapper.orderByDesc(Coupon::getCreatedAt);
        
        Page<Coupon> result = couponMapper.selectPage(pageParam, wrapper);
        List<CouponVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public CouponDetailVO getCouponById(Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            throw new BizException(600201, "优惠券模板不存在");
        }
        return convertToDetailVO(coupon);
    }

    @Override
    @Transactional
    public CouponVO createCoupon(CouponCreateDTO dto) {
        Coupon coupon = new Coupon();
        BeanUtils.copyProperties(dto, coupon);
        coupon.setCouponNo(generateCouponNo());
        coupon.setStatus(CouponStatusEnum.DRAFT.getCode());
        coupon.setIssuedQuantity(0);
        coupon.setUsedQuantity(0);
        couponMapper.insert(coupon);
        log.info("创建优惠券模板成功，couponNo: {}", coupon.getCouponNo());
        return convertToVO(coupon);
    }

    @Override
    @Transactional
    public CouponVO updateCoupon(Long id, CouponCreateDTO dto) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            throw new BizException(600201, "优惠券模板不存在");
        }
        if (!CouponStatusEnum.DRAFT.getCode().equals(coupon.getStatus())
                && !CouponStatusEnum.REJECTED.getCode().equals(coupon.getStatus())) {
            throw new BizException(600202, "只有草稿或已驳回状态的优惠券可以修改");
        }
        BeanUtils.copyProperties(dto, coupon, "id");
        coupon.setId(id);
        couponMapper.updateById(coupon);
        return convertToVO(coupon);
    }

    @Override
    @Transactional
    public void deleteCoupon(Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            throw new BizException(600201, "优惠券模板不存在");
        }
        if (!CouponStatusEnum.DRAFT.getCode().equals(coupon.getStatus())) {
            throw new BizException(600202, "只有草稿状态的优惠券可以删除");
        }
        couponMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void submitForApproval(Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            throw new BizException(600201, "优惠券模板不存在");
        }
        if (!CouponStatusEnum.DRAFT.getCode().equals(coupon.getStatus())
                && !CouponStatusEnum.REJECTED.getCode().equals(coupon.getStatus())) {
            throw new BizException(600202, "当前状态不允许提交审批");
        }
        coupon.setStatus(CouponStatusEnum.PENDING.getCode());
        couponMapper.updateById(coupon);
    }

    @Override
    @Transactional
    public void approveCoupon(Long id, Boolean approved, String remark) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            throw new BizException(600201, "优惠券模板不存在");
        }
        if (!CouponStatusEnum.PENDING.getCode().equals(coupon.getStatus())) {
            throw new BizException(600202, "只有待审批状态的优惠券可以审批");
        }
        if (approved) {
            coupon.setStatus(CouponStatusEnum.APPROVED.getCode());
            coupon.setApprovedAt(LocalDateTime.now());
        } else {
            coupon.setStatus(CouponStatusEnum.REJECTED.getCode());
        }
        coupon.setRemark(remark);
        couponMapper.updateById(coupon);
    }

    @Override
    @Transactional
    public void issueCoupon(Long id, CouponIssueDTO dto) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            throw new BizException(600201, "优惠券模板不存在");
        }
        if (!CouponStatusEnum.APPROVED.getCode().equals(coupon.getStatus())
                && !CouponStatusEnum.RELEASING.getCode().equals(coupon.getStatus())) {
            throw new BizException(600203, "只有已审批或发放中状态的优惠券可以发放");
        }
        
        List<Long> customerIds = dto.getCustomerIds();
        if (customerIds == null || customerIds.isEmpty()) {
            throw new BizException(600204, "发放客户列表不能为空");
        }
        
        // 检查剩余数量
        int remaining = coupon.getTotalQuantity() - coupon.getIssuedQuantity();
        if (remaining < customerIds.size()) {
            throw new BizException(600205, "优惠券剩余数量不足");
        }
        
        // 检查每人限领
        int perLimit = coupon.getPerLimit();
        List<CouponRecord> records = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (Long customerId : customerIds) {
            int issuedCount = couponRecordMapper.countByCouponIdAndCustomerId(id, customerId);
            if (issuedCount >= perLimit) {
                log.warn("客户{}已达到领取限制", customerId);
                continue;
            }
            
            CouponRecord record = new CouponRecord();
            record.setCouponNo(generateCouponRecordNo());
            record.setCouponId(id);
            record.setCustomerId(customerId);
            record.setStatus(CouponRecordStatusEnum.ISSUED.getCode());
            record.setDiscountValue(coupon.getDiscountValue());
            record.setMinOrderAmount(coupon.getMinOrderAmount());
            record.setMaxDiscountAmount(coupon.getMaxDiscountAmount());
            
            // 计算有效期
            if ("FIXED_DATE".equals(coupon.getValidType())) {
                record.setValidStartTime(coupon.getValidStartDate().atStartOfDay());
                record.setValidEndTime(coupon.getValidEndDate().atTime(23, 59, 59));
            } else {
                record.setValidStartTime(now);
                record.setValidEndTime(now.plusDays(coupon.getValidDays()));
            }
            
            record.setIssuedAt(now);
            record.setIssueType(dto.getIssueType());
            record.setActivityId(coupon.getActivityId());
            records.add(record);
        }
        
        if (!records.isEmpty()) {
            // 批量插入
            for (CouponRecord record : records) {
                couponRecordMapper.insert(record);
            }
            
            // 更新已发放数量
            coupon.setIssuedQuantity(coupon.getIssuedQuantity() + records.size());
            if (coupon.getIssuedQuantity() >= coupon.getTotalQuantity()) {
                coupon.setStatus(CouponStatusEnum.EXHAUSTED.getCode());
            } else {
                coupon.setStatus(CouponStatusEnum.RELEASING.getCode());
            }
            couponMapper.updateById(coupon);
        }
        
        log.info("发放优惠券成功，couponId: {}, 发放数量: {}", id, records.size());
    }

    @Override
    @Transactional
    public void stopIssue(Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            throw new BizException(600201, "优惠券模板不存在");
        }
        if (!CouponStatusEnum.RELEASING.getCode().equals(coupon.getStatus())) {
            throw new BizException(600202, "只有发放中状态的优惠券可以停止发放");
        }
        coupon.setStatus(CouponStatusEnum.ISSUED.getCode());
        couponMapper.updateById(coupon);
    }

    @Override
    @Transactional
    public CouponVerifyResultVO verifyCoupon(CouponVerifyDTO dto) {
        CouponRecord record = couponRecordMapper.selectByCouponNo(dto.getCouponNo());
        CouponVerifyResultVO result = new CouponVerifyResultVO();
        result.setCouponNo(dto.getCouponNo());
        result.setVerified(false);
        result.setUsed(false);
        
        if (record == null) {
            return result;
        }
        
        Coupon coupon = couponMapper.selectById(record.getCouponId());
        if (coupon != null) {
            result.setCouponName(coupon.getCouponName());
            result.setCouponType(coupon.getCouponType());
        }
        
        result.setDiscountValue(record.getDiscountValue());
        result.setMinOrderAmount(record.getMinOrderAmount());
        
        // 验证状态
        if (!CouponRecordStatusEnum.ISSUED.getCode().equals(record.getStatus())) {
            return result;
        }
        
        // 验证归属
        if (!record.getCustomerId().equals(dto.getCustomerId())) {
            return result;
        }
        
        // 验证有效期
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(record.getValidStartTime()) || now.isAfter(record.getValidEndTime())) {
            return result;
        }
        
        // 验证订单金额
        if (record.getMinOrderAmount() != null 
                && dto.getOrderAmount().compareTo(record.getMinOrderAmount()) < 0) {
            return result;
        }
        
        // 计算优惠金额
        BigDecimal discountAmount = calculateDiscountAmount(record, dto.getOrderAmount());
        result.setDiscountAmount(discountAmount);
        result.setVerified(true);
        
        // 如果不是仅验证，则执行核销
        if (!Boolean.TRUE.equals(dto.getVerifyOnly())) {
            record.setStatus(CouponRecordStatusEnum.USED.getCode());
            record.setUsedAt(now);
            record.setOrderNo(dto.getOrderNo());
            record.setOrderAmount(dto.getOrderAmount());
            record.setDiscountAmount(discountAmount);
            couponRecordMapper.updateById(record);
            
            // 更新优惠券使用数量
            couponMapper.incrementUsedQuantity(record.getCouponId());
            
            result.setUsed(true);
            log.info("核销优惠券成功，couponNo: {}, orderNo: {}", dto.getCouponNo(), dto.getOrderNo());
        }
        
        return result;
    }

    @Override
    @Transactional
    public void rollbackCoupon(String couponNo, String orderNo) {
        CouponRecord record = couponRecordMapper.selectByCouponNo(couponNo);
        if (record == null) {
            throw new BizException(600206, "优惠券记录不存在");
        }
        if (!orderNo.equals(record.getOrderNo())) {
            throw new BizException(600207, "订单号不匹配");
        }
        if (!CouponRecordStatusEnum.USED.getCode().equals(record.getStatus())) {
            throw new BizException(600208, "优惠券未使用，无法回滚");
        }
        
        record.setStatus(CouponRecordStatusEnum.ISSUED.getCode());
        record.setUsedAt(null);
        record.setOrderNo(null);
        record.setOrderAmount(null);
        record.setDiscountAmount(null);
        couponRecordMapper.updateById(record);
        
        log.info("回滚优惠券核销成功，couponNo: {}, orderNo: {}", couponNo, orderNo);
    }

    @Override
    public List<CouponRecordVO> getMyCoupons(Long customerId, String status) {
        LambdaQueryWrapper<CouponRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CouponRecord::getCustomerId, customerId);
        wrapper.eq(CouponRecord::getIsDeleted, 0);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(CouponRecord::getStatus, status);
        }
        wrapper.orderByDesc(CouponRecord::getIssuedAt);
        
        List<CouponRecord> records = couponRecordMapper.selectList(wrapper);
        return records.stream().map(this::convertToRecordVO).collect(Collectors.toList());
    }

    @Override
    public PageResult<CouponRecordVO> pageCouponRecords(Long couponId, Long customerId,
                                                         String status, String orderNo,
                                                         Integer page, Integer size) {
        Page<CouponRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<CouponRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CouponRecord::getIsDeleted, 0);
        
        if (couponId != null) {
            wrapper.eq(CouponRecord::getCouponId, couponId);
        }
        if (customerId != null) {
            wrapper.eq(CouponRecord::getCustomerId, customerId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(CouponRecord::getStatus, status);
        }
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.eq(CouponRecord::getOrderNo, orderNo);
        }
        wrapper.orderByDesc(CouponRecord::getIssuedAt);
        
        Page<CouponRecord> result = couponRecordMapper.selectPage(pageParam, wrapper);
        List<CouponRecordVO> records = result.getRecords().stream()
                .map(this::convertToRecordVO)
                .collect(Collectors.toList());
        
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    private BigDecimal calculateDiscountAmount(CouponRecord record, BigDecimal orderAmount) {
        Coupon coupon = couponMapper.selectById(record.getCouponId());
        if (coupon == null) {
            return BigDecimal.ZERO;
        }
        
        String couponType = coupon.getCouponType();
        if (CouponTypeEnum.FULL_REDUCTION.getCode().equals(couponType) 
                || CouponTypeEnum.CASH.getCode().equals(couponType)) {
            return record.getDiscountValue();
        } else if (CouponTypeEnum.DISCOUNT.getCode().equals(couponType)) {
            BigDecimal discountRate = BigDecimal.ONE.subtract(record.getDiscountValue());
            BigDecimal discountAmount = orderAmount.multiply(discountRate);
            if (record.getMaxDiscountAmount() != null 
                    && discountAmount.compareTo(record.getMaxDiscountAmount()) > 0) {
                discountAmount = record.getMaxDiscountAmount();
            }
            return discountAmount;
        }
        return BigDecimal.ZERO;
    }

    private String generateCouponNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String seq = String.format("%04d", (int) (Math.random() * 10000));
        return "CP" + date + seq;
    }

    private String generateCouponRecordNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String seq = String.format("%06d", (int) (Math.random() * 1000000));
        return "CR" + date + seq;
    }

    private CouponVO convertToVO(Coupon coupon) {
        CouponVO vo = new CouponVO();
        BeanUtils.copyProperties(coupon, vo);
        CouponTypeEnum typeEnum = CouponTypeEnum.fromCode(coupon.getCouponType());
        if (typeEnum != null) {
            vo.setCouponTypeDesc(typeEnum.getDesc());
        }
        CouponStatusEnum statusEnum = CouponStatusEnum.fromCode(coupon.getStatus());
        if (statusEnum != null) {
            vo.setStatusDesc(statusEnum.getDesc());
        }
        return vo;
    }

    private CouponDetailVO convertToDetailVO(Coupon coupon) {
        CouponDetailVO vo = new CouponDetailVO();
        BeanUtils.copyProperties(coupon, vo);
        CouponTypeEnum typeEnum = CouponTypeEnum.fromCode(coupon.getCouponType());
        if (typeEnum != null) {
            vo.setCouponTypeDesc(typeEnum.getDesc());
        }
        CouponStatusEnum statusEnum = CouponStatusEnum.fromCode(coupon.getStatus());
        if (statusEnum != null) {
            vo.setStatusDesc(statusEnum.getDesc());
        }
        return vo;
    }

    private CouponRecordVO convertToRecordVO(CouponRecord record) {
        CouponRecordVO vo = new CouponRecordVO();
        BeanUtils.copyProperties(record, vo);
        
        Coupon coupon = couponMapper.selectById(record.getCouponId());
        if (coupon != null) {
            vo.setCouponName(coupon.getCouponName());
            vo.setCouponType(coupon.getCouponType());
        }
        
        CouponRecordStatusEnum statusEnum = CouponRecordStatusEnum.fromCode(record.getStatus());
        if (statusEnum != null) {
            vo.setStatusDesc(statusEnum.getDesc());
        }
        return vo;
    }
}
