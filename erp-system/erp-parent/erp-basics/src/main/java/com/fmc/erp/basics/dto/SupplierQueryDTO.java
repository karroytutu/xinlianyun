package com.fmc.erp.basics.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 供应商查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SupplierQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 供应商编码
     */
    private String supplierCode;

    /**
     * 供应商名称（模糊查询）
     */
    private String supplierName;

    /**
     * 供应商等级：1-一级 2-二级 3-三级
     */
    private Integer supplierLevel;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;
}
