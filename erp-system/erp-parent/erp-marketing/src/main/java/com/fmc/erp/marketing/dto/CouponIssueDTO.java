package com.fmc.erp.marketing.dto;

import lombok.Data;

import java.util.List;

/**
 * 优惠券发放DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CouponIssueDTO {

    private List<Long> customerIds;
    private String customerScope;
    private List<Long> customerLevelIds;
    private String issueType = "MANUAL";
    private String remark;
}
