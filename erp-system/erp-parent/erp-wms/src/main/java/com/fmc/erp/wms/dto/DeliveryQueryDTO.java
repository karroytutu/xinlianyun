package com.fmc.erp.wms.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 配送单查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DeliveryQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 配送单号（模糊查询）
     */
    private String deliveryNo;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 状态：1-待发货 2-配送中 3-已送达 4-签收异常
     */
    private Integer status;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;
}
