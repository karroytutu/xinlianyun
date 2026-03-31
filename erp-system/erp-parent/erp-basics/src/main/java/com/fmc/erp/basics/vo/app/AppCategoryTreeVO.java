package com.fmc.erp.basics.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * C端商品分类树VO
 * <p>
 * 用于小程序商城展示商品分类树形结构
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppCategoryTreeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类ID
     */
    private Long id;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 分类编码
     */
    private String categoryCode;

    /**
     * 父分类ID
     */
    private Long parentId;

    /**
     * 分类图标URL
     */
    private String icon;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 子分类列表
     */
    private List<AppCategoryTreeVO> children;
}
