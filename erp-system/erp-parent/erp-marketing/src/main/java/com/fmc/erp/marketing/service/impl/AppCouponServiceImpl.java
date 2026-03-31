package com.fmc.erp.marketing.service.impl;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.marketing.entity.Coupon;
import com.fmc.erp.marketing.entity.CouponRecord;
import com.fmc.erp.marketing.enums.CouponRecordStatusEnum;
import com.fmc.erp.marketing.enums.CouponTypeEnum;
import com.fmc.erp.marketing.mapper.CouponMapper;
import com.fmc.erp.marketing.mapper.CouponRecordMapper;
import com.fmc.erp.marketing.service.AppCouponService;
import com.fmc.erp.marketing.vo.app.AppCouponVO;
import com.fmc.erp.marketing.vo.app.AppMyCouponVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * C端优惠券服务实现
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppCouponServiceImpl implements AppCouponService {

    private final CouponMapper couponMapper;
    private final CouponRecordMapper couponRecordMapper;

    @Override
    public PageResult<AppCouponVO> getClaimableCoupons(Long customerId, Integer page, Integer size) {
        List<Coupon> coupons = couponMapper.selectClaimableCoupons();
        
        // 手动分页
        int total = coupons.size();
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, total);
        
        List<AppCouponVO> records;
        if (fromIndex >= total) {
            records = List.of();
        } else {
            records = coupons.subList(fromIndex, toIndex).stream()
                    .map(coupon -> convertToCouponVO(coupon, customerId))
                    .collect(Collectors.toList());
        }
        
        return PageResult.of(records, total, size, page);
    }

    @Override
    @Transactional
    public Long claimCoupon(Long couponId, Long customerId) {
        // 1. 查询优惠券
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new BizException(115001, "优惠券不存在");
        }
        
        // 2. 校验优惠券状态
        if (!"APPROVED".equals(coupon.getStatus()) && !"RELEASING".equals(coupon.getStatus())) {
            throw new BizException(115004, "优惠券已过期或不可领取");
        }
        
        // 3. 校验发放时间
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getIssueStartTime() != null && now.isBefore(coupon.getIssueStartTime())) {
            throw new BizException(115004, "优惠券未开始发放");
        }
        if (coupon.getIssueEndTime() != null && now.isAfter(coupon.getIssueEndTime())) {
            throw new BizException(115004, "优惠券已结束发放");
        }
        
        // 4. 校验每人限领
        int claimedCount = couponRecordMapper.countByCouponIdAndCustomerId(couponId, customerId);
        if (claimedCount >= coupon.getPerLimit()) {
            throw new BizException(115003, "您已领取过该优惠券");
        }
        
        // 5. 使用乐观锁扣减库存
        int updated = couponMapper.tryIncrementIssuedQuantity(couponId);
        if (updated == 0) {
            throw new BizException(115002, "优惠券已领完");
        }
        
        // 6. 创建优惠券记录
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
        record.setIssueType("ACTIVITY"); // C端领取
        
        couponRecordMapper.insert(record);
        
        log.info("客户领取优惠券成功，customerId: {}, couponId: {}, recordId: {}", 
                customerId, couponId, record.getId());
        
        return record.getId();
    }

    @Override
    public PageResult<AppMyCouponVO> getMyCoupons(Long customerId, String status, Integer page, Integer size) {
        // 转换状态参数
        String recordStatus = convertStatusParam(status);
        
        List<CouponRecord> records = couponRecordMapper.selectMyCouponsByCustomerId(customerId, recordStatus);
        
        // 手动分页
        int total = records.size();
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, total);
        
        List<AppMyCouponVO> voList;
        if (fromIndex >= total) {
            voList = List.of();
        } else {
            voList = records.subList(fromIndex, toIndex).stream()
                    .map(this::convertToMyCouponVO)
                    .collect(Collectors.toList());
        }
        
        return PageResult.of(voList, total, size, page);
    }

    /**
     * 转换状态参数（C端状态转内部状态）
     */
    private String convertStatusParam(String status) {
        if (status == null || status.isEmpty()) {
            return null;
        }
        switch (status.toUpperCase()) {
            case "UNUSED":
                return "ISSUED";
            case "USED":
                return "USED";
            case "EXPIRED":
                return "EXPIRED";
            default:
                return status;
        }
    }

    /**
     * 转换为可领取优惠券VO
     */
    private AppCouponVO convertToCouponVO(Coupon coupon, Long customerId) {
        AppCouponVO vo = new AppCouponVO();
        vo.setCouponId(coupon.getId());
        vo.setCouponName(coupon.getCouponName());
        vo.setCouponType(coupon.getCouponType());
        vo.setMinOrderAmount(coupon.getMinOrderAmount());
        vo.setStartTime(coupon.getIssueStartTime());
        vo.setEndTime(coupon.getIssueEndTime());
        vo.setTotalQuantity(coupon.getTotalQuantity());
        
        // 计算剩余数量
        int remainQuantity = coupon.getTotalQuantity() - coupon.getIssuedQuantity();
        vo.setRemainQuantity(remainQuantity);
        
        // 设置类型名称
        CouponTypeEnum typeEnum = CouponTypeEnum.fromCode(coupon.getCouponType());
        if (typeEnum != null) {
            vo.setCouponTypeName(typeEnum.getDesc());
        }
        
        // 设置优惠金额/折扣率
        if ("DISCOUNT".equals(coupon.getCouponType())) {
            vo.setDiscountRate(coupon.getDiscountValue());
        } else {
            vo.setDiscountAmount(coupon.getDiscountValue());
        }
        
        // 检查是否已领取
        int claimedCount = couponRecordMapper.countByCouponIdAndCustomerId(coupon.getId(), customerId);
        vo.setClaimed(claimedCount > 0);
        
        return vo;
    }

    /**
     * 转换为我的优惠券VO
     */
    private AppMyCouponVO convertToMyCouponVO(CouponRecord record) {
        AppMyCouponVO vo = new AppMyCouponVO();
        vo.setRecordId(record.getId());
        vo.setCouponId(record.getCouponId());
        vo.setDiscountAmount(record.getDiscountValue());
        vo.setMinOrderAmount(record.getMinOrderAmount());
        vo.setExpireTime(record.getValidEndTime());
        vo.setUsedTime(record.getUsedAt());
        
        // 转换状态显示
        String status = record.getStatus();
        if ("ISSUED".equals(status)) {
            vo.setStatus("UNUSED");
        } else {
            vo.setStatus(status);
        }
        
        // 查询优惠券信息
        Coupon coupon = couponMapper.selectById(record.getCouponId());
        if (coupon != null) {
            vo.setCouponName(coupon.getCouponName());
            vo.setCouponType(coupon.getCouponType());
            
            CouponTypeEnum typeEnum = CouponTypeEnum.fromCode(coupon.getCouponType());
            if (typeEnum != null) {
                vo.setCouponTypeName(typeEnum.getDesc());
            }
            
            // 折扣券设置折扣率
            if ("DISCOUNT".equals(coupon.getCouponType())) {
                vo.setDiscountRate(record.getDiscountValue());
            }
        }
        
        return vo;
    }

    /**
     * 生成优惠券编号
     */
    private String generateCouponRecordNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String seq = String.format("%06d", (int) (Math.random() * 1000000));
        return "CR" + date + seq;
    }
}
