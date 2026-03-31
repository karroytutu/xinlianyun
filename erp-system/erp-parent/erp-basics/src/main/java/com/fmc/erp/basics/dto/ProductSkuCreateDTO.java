package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品SKU创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ProductSkuCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * SKU编码
     */
    @NotBlank(message = "SKU编码不能为空")
    @Size(max = 50, message = "SKU编码不能超过50个字符")
    private String skuCode;

    /**
     * SKU名称
     */
    @NotBlank(message = "SKU名称不能为空")
    @Size(max = 200, message = "SKU名称不能超过200个字符")
    private String skuName;

    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /**
     * 规格
     */
    @Size(max = 200, message = "规格不能超过200个字符")
    private String spec;

    /**
     * 条形码
     */
    @Size(max = 50, message = "条形码不能超过50个字符")
    private String barcode;

    /**
     * 单位
     */
    @NotBlank(message = "单位不能为空")
    @Size(max = 20, message = "单位不能超过20个字符")
    private String unit;

    /**
     * 销售价
     */
    private BigDecimal salePrice;

    /**
     * 成本价
     */
    private BigDecimal costPrice;

    /**
     * 是否默认：1-是 0-否
     */
    private Integer isDefault = 0;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
