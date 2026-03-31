package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品SKU更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ProductSkuUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    @NotNull(message = "SKU ID不能为空")
    private Long id;

    /**
     * SKU名称
     */
    @Size(max = 200, message = "SKU名称不能超过200个字符")
    private String skuName;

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
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
