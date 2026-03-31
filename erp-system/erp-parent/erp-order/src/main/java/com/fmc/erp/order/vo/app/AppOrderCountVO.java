package com.fmc.erp.order.vo.app;

import lombok.Data;

import java.io.Serializable;

/**
 * C端各状态订单数量统计VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppOrderCountVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 待审核订单数量（SUBMITTED）
     */
    private long pending;

    /**
     * 已确认订单数量（CONFIRMED/IN_WAREHOUSE）
     */
    private long confirmed;

    /**
     * 配送中订单数量（SHIPPED）
     */
    private long delivering;

    /**
     * 已完成订单数量（COMPLETED/DELIVERED）
     */
    private long completed;

    /**
     * 已取消订单数量（CANCELLED）
     */
    private long cancelled;
}
