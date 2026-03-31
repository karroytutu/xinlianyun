package com.fmc.erp.basics.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 商品详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductDetailVO extends ProductVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * SKU列表
     */
    private List<ProductSkuVO> skuList;
}
