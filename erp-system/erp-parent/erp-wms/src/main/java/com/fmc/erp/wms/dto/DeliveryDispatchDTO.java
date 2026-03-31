package com.fmc.erp.wms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 配送调度DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class DeliveryDispatchDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 配送单ID
     */
    @NotNull(message = "配送单ID不能为空")
    private Long deliveryId;

    /**
     * 配送员ID
     */
    private Long deliveryPersonId;

    /**
     * 配送员姓名
     */
    @NotBlank(message = "配送员姓名不能为空")
    private String deliveryPerson;

    /**
     * 配送员电话
     */
    private String deliveryPhone;

    /**
     * 车辆ID
     */
    private Long vehicleId;

    /**
     * 车牌号
     */
    private String vehicleNo;
}
