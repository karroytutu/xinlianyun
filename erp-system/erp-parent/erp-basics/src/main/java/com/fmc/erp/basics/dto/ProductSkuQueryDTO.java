package com.fmc.erp.basics.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品SKU查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductSkuQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * 条形码
     */
    private String barcode;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;
}
