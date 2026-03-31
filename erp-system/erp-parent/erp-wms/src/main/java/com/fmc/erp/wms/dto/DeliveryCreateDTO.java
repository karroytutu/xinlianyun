package com.fmc.erp.wms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 配送单创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class DeliveryCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 出库单ID
     */
    @NotNull(message = "出库单ID不能为空")
    private Long outboundId;

    /**
     * 出库单编号
     */
    private String outboundNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 客户电话
     */
    private String customerPhone;

    /**
     * 配送地址
     */
    @NotBlank(message = "配送地址不能为空")
    private String destination;

    /**
     * 配送总数量
     */
    private BigDecimal totalQty;

    /**
     * 备注
     */
    private String remark;
}
