package com.fmc.erp.wms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 入库单创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InboundCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * 入库类型：1-采购入库 2-退货入库 3-调拨入库
     */
    @NotNull(message = "入库类型不能为空")
    private Integer inboundType;

    /**
     * 来源单据ID
     */
    private Long sourceId;

    /**
     * 来源单据编号
     */
    private String sourceNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 入库明细列表
     */
    @NotEmpty(message = "入库明细不能为空")
    @Valid
    private List<InboundItemDTO> items;
}
