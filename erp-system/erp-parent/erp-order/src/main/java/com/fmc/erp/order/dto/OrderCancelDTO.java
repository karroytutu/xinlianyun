package com.fmc.erp.order.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单取消DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OrderCancelDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 取消原因
     */
    @Size(max = 500, message = "取消原因不能超过500个字符")
    private String cancelReason;
}
