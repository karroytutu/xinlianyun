package com.fmc.erp.marketing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券模板创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CouponCreateDTO {

    @NotBlank(message = "优惠券名称不能为空")
    @Size(max = 100, message = "优惠券名称最长100字符")
    private String couponName;

    @NotBlank(message = "优惠券类型不能为空")
    private String couponType;

    private Long promotionId;
    private Long activityId;

    @Size(max = 500, message = "描述最长500字符")
    private String description;

    @NotNull(message = "优惠值不能为空")
    private BigDecimal discountValue;

    private BigDecimal minOrderAmount;
    private BigDecimal maxDiscountAmount;

    @NotBlank(message = "有效期类型不能为空")
    private String validType;

    private LocalDate validStartDate;
    private LocalDate validEndDate;
    private Integer validDays;

    @NotNull(message = "发放总数量不能为空")
    private Integer totalQuantity;

    @NotNull(message = "每人限领数量不能为空")
    private Integer perLimit;

    @NotBlank(message = "适用范围不能为空")
    private String applyScope;

    private List<Long> applyProductIds;
    private List<Long> applyCategoryIds;

    @NotBlank(message = "客户范围不能为空")
    private String customerScope;

    private List<Long> customerLevelIds;
    private List<Long> customerIds;

    private LocalDateTime issueStartTime;
    private LocalDateTime issueEndTime;

    private String remark;
}
