package com.fmc.erp.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单状态更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OrderStatusUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单状态
     */
    @NotNull(message = "订单状态不能为空")
    private Integer orderStatus;

    /**
     * 备注
     */
    private String remark;
}
