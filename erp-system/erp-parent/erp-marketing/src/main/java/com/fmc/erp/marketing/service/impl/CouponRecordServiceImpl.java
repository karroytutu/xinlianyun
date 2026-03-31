package com.fmc.erp.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.marketing.entity.Coupon;
import com.fmc.erp.marketing.entity.CouponRecord;
import com.fmc.erp.marketing.enums.CouponRecordStatusEnum;
import com.fmc.erp.marketing.enums.CouponStatusEnum;
import com.fmc.erp.marketing.mapper.CouponMapper;
import com.fmc.erp.marketing.mapper.CouponRecordMapper;
import com.fmc.erp.marketing.service.ICouponRecordService;
import com.fmc.erp.marketing.vo.CouponRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CouponRecordServiceImpl implements ICouponRecordService {

    private final CouponRecordMapper couponRecordMapper;
    private final CouponMapper couponMapper;

    @Override
    public CouponRecord getById(Long id) {
        return couponRecordMapper.selectById(id);
    }

    @Override
    public CouponRecord getByCouponNo(String couponNo) {
        return couponRecordMapper.selectByCouponNo(couponNo);
    }

    @Override
    public List<CouponRecordVO> getCustomerCoupons(Long customerId, String status) {
        LambdaQueryWrapper<CouponRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CouponRecord::getCustomerId, customerId);
        wrapper.eq(CouponRecord::getIsDeleted, 0);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(CouponRecord::getStatus, status);
        }
        wrapper.orderByDesc(CouponRecord::getIssuedAt);
        
        List<CouponRecord> records = couponRecordMapper.selectList(wrapper);
        return records.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public PageResult<CouponRecordVO> pageRecords(Long couponId, Long customerId, String status, Integer page, Integer size) {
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
        wrapper.orderByDesc(CouponRecord::getIssuedAt);
        
        Page<CouponRecord> result = couponRecordMapper.selectPage(pageParam, wrapper);
        List<CouponRecordVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public void batchIssue(Long couponId, List<Long> customerIds, String issueType) {
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new BizException(600201, "优惠券模板不存在");
        }
        
        // 检查剩余数量
        int remaining = coupon.getTotalQuantity() - coupon.getIssuedQuantity();
        if (remaining < customerIds.size()) {
            throw new BizException(600205, "优惠券剩余数量不足");
        }
        
        int perLimit = coupon.getPerLimit();
        List<CouponRecord> records = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (Long customerId : customerIds) {
            // 检查每人限领
            int issuedCount = couponRecordMapper.countByCouponIdAndCustomerId(couponId, customerId);
            if (issuedCount >= perLimit) {
                log.warn("客户{}已达到领取限制", customerId);
                continue;
            }
            
            CouponRecord record = new CouponRecord();
            record.setCouponNo(generateCouponRecordNo());
            record.setCouponId(couponId);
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
            record.setIssueType(issueType);
            record.setActivityId(coupon.getActivityId());
            records.add(record);
        }
        
        if (!records.isEmpty()) {
            for (CouponRecord record : records) {
                couponRecordMapper.insert(record);
            }
            
            // 更新已发放数量
            coupon.setIssuedQuantity(coupon.getIssuedQuantity() + records.size());
            if (coupon.getIssuedQuantity() >= coupon.getTotalQuantity()) {
                coupon.setStatus(CouponStatusEnum.EXHAUSTED.getCode());
            }
            couponMapper.updateById(coupon);
        }
        
        log.info("批量发放优惠券成功，couponId: {}, 发放数量: {}", couponId, records.size());
    }

    @Override
    @Transactional
    public void useCoupon(Long recordId, String orderNo, Long usedBy) {
        CouponRecord record = couponRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException(600206, "优惠券记录不存在");
        }
        if (!CouponRecordStatusEnum.ISSUED.getCode().equals(record.getStatus())) {
            throw new BizException(600208, "优惠券状态无效，无法使用");
        }
        
        record.setStatus(CouponRecordStatusEnum.USED.getCode());
        record.setUsedAt(LocalDateTime.now());
        record.setOrderNo(orderNo);
        record.setUsedBy(usedBy);
        couponRecordMapper.updateById(record);
        
        // 更新优惠券使用数量
        couponMapper.incrementUsedQuantity(record.getCouponId());
        
        log.info("核销优惠券成功，recordId: {}, orderNo: {}", recordId, orderNo);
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
    public int updateExpiredStatus() {
        int count = couponRecordMapper.batchUpdateExpiredStatus();
        log.info("更新过期优惠券状态，影响记录数: {}", count);
        return count;
    }

    private String generateCouponRecordNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String seq = String.format("%06d", (int) (Math.random() * 1000000));
        return "CR" + date + seq;
    }

    private CouponRecordVO convertToVO(CouponRecord record) {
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
