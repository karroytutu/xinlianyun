package com.fmc.erp.order.dto.app;

import lombok.Data;

import java.io.Serializable;

/**
 * C端取消订单请求DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppCancelOrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 取消原因
     */
    private String cancelReason;
}
