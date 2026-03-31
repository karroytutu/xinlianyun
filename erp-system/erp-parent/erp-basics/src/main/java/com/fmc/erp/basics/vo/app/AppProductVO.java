package com.fmc.erp.basics.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * C端商品列表VO
 * <p>
 * 用于小程序商城展示商品列表，字段精简
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppProductVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    private Long id;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 商品主图URL
     */
    private String mainImage;

    /**
     * 默认售价（最低SKU价格）
     */
    private BigDecimal minPrice;

    /**
     * 最高SKU价格
     */
    private BigDecimal maxPrice;

    /**
     * 默认SKU信息
     */
    private AppProductSkuVO defaultSku;

    /**
     * SKU列表
     */
    private List<AppProductSkuVO> skuList;

    /**
     * 销量
     */
    private Integer salesCount;

    /**
     * 是否热销
     */
    private Boolean isHot;

    /**
     * 是否新品
     */
    private Boolean isNew;

    /**
     * 促销标签
     */
    private String promotionTag;
}
