package com.fmc.erp.crm.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 投诉建议查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ComplaintQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 投诉类型：1-投诉 2-建议
     */
    private Integer complaintType;

    /**
     * 投诉分类：1-产品质量 2-配送服务 3-价格问题 4-售后服务 5-其他
     */
    private Integer complaintCategory;

    /**
     * 优先级：1-紧急 2-普通 3-低优先级
     */
    private Integer priority;

    /**
     * 状态：1-待处理 2-处理中 3-已处理 4-已关闭
     */
    private Integer status;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}
