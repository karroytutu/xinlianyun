package com.fmc.erp.basics.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 商品编码（精确查询）
     */
    private String productCode;

    /**
     * 商品名称（模糊查询）
     */
    private String productName;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 品牌
     */
    private String brand;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;
}
