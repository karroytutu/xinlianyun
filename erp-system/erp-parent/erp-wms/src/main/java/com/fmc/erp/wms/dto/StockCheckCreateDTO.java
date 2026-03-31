package com.fmc.erp.wms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 盘点单创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class StockCheckCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * 盘点类型：1-全盘 2-抽盘 3-循环盘
     */
    @NotNull(message = "盘点类型不能为空")
    private Integer checkType;

    /**
     * 备注
     */
    private String remark;

    /**
     * 盘点SKU列表（抽盘时指定SKU列表）
     */
    private List<Long> skuIds;
}
