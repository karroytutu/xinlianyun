package com.fmc.erp.wms.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 仅显示预警库存
     */
    private Boolean alertOnly;
}
