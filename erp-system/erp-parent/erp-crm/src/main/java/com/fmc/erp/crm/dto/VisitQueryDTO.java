package com.fmc.erp.crm.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 拜访记录查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VisitQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 拜访人ID（销售员）
     */
    private Long salespersonId;

    /**
     * 拜访类型：1-上门拜访 2-电话沟通 3-微信沟通
     */
    private Integer visitType;

    /**
     * 拜访目的：1-日常维护 2-新品推广 3-问题跟进 4-收款 5-其他
     */
    private Integer visitPurpose;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}
