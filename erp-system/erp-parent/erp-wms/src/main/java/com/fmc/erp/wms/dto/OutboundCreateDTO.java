package com.fmc.erp.wms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 出库单创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OutboundCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * 出库类型：1-销售出库 2-调拨出库 3-报损出库
     */
    @NotNull(message = "出库类型不能为空")
    private Integer outboundType;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 关联订单编号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 出库明细列表
     */
    @NotEmpty(message = "出库明细不能为空")
    @Valid
    private List<OutboundItemDTO> items;
}
