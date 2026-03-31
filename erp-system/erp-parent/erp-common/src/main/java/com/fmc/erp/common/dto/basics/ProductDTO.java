package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品信息DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ProductDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private Long id;

    /** 商品编码 */
    private String productCode;

    /** 商品名称 */
    private String productName;

    /** 分类ID */
    private Long categoryId;

    /** 分类名称 */
    private String categoryName;

    /** 品牌 */
    private String brand;

    /** 产地 */
    private String origin;

    /** 基本单位 */
    private String baseUnit;

    /** 默认销售价格 */
    private BigDecimal defaultPrice;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 商品图片URL */
    private String imageUrl;

    /** 状态：1-上架 0-下架 */
    private Integer status;
}
