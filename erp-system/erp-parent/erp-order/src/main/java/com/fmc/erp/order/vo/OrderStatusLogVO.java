package com.fmc.erp.order.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单状态日志VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OrderStatusLogVO {

    private Long id;

    private Long orderId;

    private String orderNo;

    private Integer orderType;

    private Integer fromStatus;

    private String fromStatusName;

    private Integer toStatus;

    private String toStatusName;

    private String remark;

    private Long operatorId;

    private String operatorName;

    private LocalDateTime createdAt;
}
