package com.fmc.erp.order.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 配送状态更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class DeliveryStatusUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 配送状态：1-待配送 2-配送中 3-已送达
     */
    private Integer deliveryStatus;

    /**
     * 实际送达时间
     */
    private LocalDateTime actualDeliveryTime;

    /**
     * 备注
     */
    private String remark;
}
