package com.fmc.erp.basics.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 仓库查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WarehouseQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库编码
     */
    private String warehouseCode;

    /**
     * 仓库名称（模糊查询）
     */
    private String warehouseName;

    /**
     * 仓库类型：1-普通仓 2-冷藏仓 3-恒温仓
     */
    private Integer warehouseType;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;
}
