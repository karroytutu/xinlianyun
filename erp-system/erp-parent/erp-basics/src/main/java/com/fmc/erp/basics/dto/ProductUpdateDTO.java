package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ProductUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long id;

    /**
     * 商品名称
     */
    @Size(max = 200, message = "商品名称不能超过200个字符")
    private String productName;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 品牌
     */
    @Size(max = 100, message = "品牌不能超过100个字符")
    private String brand;

    /**
     * 产地
     */
    @Size(max = 100, message = "产地不能超过100个字符")
    private String origin;

    /**
     * 基本单位
     */
    @Size(max = 20, message = "基本单位不能超过20个字符")
    private String baseUnit;

    /**
     * 默认售价
     */
    private BigDecimal defaultPrice;

    /**
     * 成本价
     */
    private BigDecimal costPrice;

    /**
     * 图片URL
     */
    @Size(max = 500, message = "图片URL不能超过500个字符")
    private String imageUrl;

    /**
     * 商品描述
     */
    private String description;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
