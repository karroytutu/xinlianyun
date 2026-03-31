package com.fmc.erp.basics.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 商品分类树VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductCategoryTreeVO extends ProductCategoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 子分类列表
     */
    private List<ProductCategoryTreeVO> children;
}
