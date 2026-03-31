package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品SKU实体
 * <p>
 * 对应数据库表：mst_product_sku
 * 用于管理商品的SKU信息，一个商品可以有多个SKU
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_product_sku")
public class ProductSkuEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品编码（冗余字段）
     */
    private String productCode;

    /**
     * 商品名称（冗余字段）
     */
    private String productName;

    /**
     * 规格描述
     */
    private String spec;

    /**
     * 条形码
     */
    private String barcode;

    /**
     * 单位
     */
    private String unit;

    /**
     * 销售价格
     */
    private BigDecimal salePrice;

    /**
     * 成本价格
     */
    private BigDecimal costPrice;

    /**
     * 是否默认SKU：1-是 0-否
     */
    private Integer isDefault;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
