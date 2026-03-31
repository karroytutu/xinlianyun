package com.fmc.erp.basics.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * C端商品SKU VO
 * <p>
 * 用于小程序商城展示商品SKU信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppProductSkuVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    private Long id;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 规格描述
     */
    private String spec;

    /**
     * 单位
     */
    private String unit;

    /**
     * 条形码
     */
    private String barcode;

    /**
     * 销售价格
     */
    private BigDecimal salePrice;

    /**
     * 是否默认SKU：1-是 0-否
     */
    private Integer isDefault;
}
