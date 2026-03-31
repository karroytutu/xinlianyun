package com.fmc.erp.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 销售订单创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SalesOrderCreateDTO {

    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    private Long salespersonId;

    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    private LocalDate orderDate;

    private LocalDate expectedDeliveryDate;

    private String receiverName;

    private String receiverPhone;

    private String province;

    private String city;

    private String district;

    private String receiverAddress;

    private String remark;

    @NotEmpty(message = "订单明细不能为空")
    @Valid
    private List<SalesOrderItemCreateDTO> items;
}
