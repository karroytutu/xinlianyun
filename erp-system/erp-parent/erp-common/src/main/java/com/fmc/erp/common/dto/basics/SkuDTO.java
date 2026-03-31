package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * SKU信息DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SkuDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** SKU ID */
    private Long id;

    /** SKU编码 */
    private String skuCode;

    /** SKU名称 */
    private String skuName;

    /** 商品ID */
    private Long productId;

    /** 商品编码 */
    private String productCode;

    /** 商品名称 */
    private String productName;

    /** 规格描述 */
    private String spec;

    /** 条形码 */
    private String barcode;

    /** 单位 */
    private String unit;

    /** 销售价格 */
    private BigDecimal salePrice;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 是否默认SKU */
    private Integer isDefault;

    /** 状态：1-启用 0-禁用 */
    private Integer status;
}
