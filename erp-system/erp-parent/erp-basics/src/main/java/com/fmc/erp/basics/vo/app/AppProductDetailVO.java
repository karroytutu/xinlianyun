package com.fmc.erp.basics.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * C端商品详情VO
 * <p>
 * 用于小程序商城展示商品详情，包含SKU列表和描述信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppProductDetailVO implements Serializable {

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
     * 品牌
     */
    private String brand;

    /**
     * 产地
     */
    private String origin;

    /**
     * 商品主图URL
     */
    private String mainImage;

    /**
     * 商品图片列表（当前基于单张图片，以列表形式返回）
     */
    private List<String> images;

    /**
     * 商品描述
     */
    private String description;

    /**
     * SKU列表
     */
    private List<AppProductSkuVO> skuList;

    /**
     * 默认SKU
     */
    private AppProductSkuVO defaultSku;

    /**
     * 最低售价
     */
    private BigDecimal minPrice;

    /**
     * 最高售价
     */
    private BigDecimal maxPrice;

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
     * 商品状态：1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
