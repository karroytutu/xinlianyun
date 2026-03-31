package com.fmc.erp.basics.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 商品分类查询DTO
 * <p>
 * 树形结构查询，不分页
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CategoryQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类名称（模糊查询）
     */
    private String categoryName;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 父分类ID
     */
    private Long parentId;
}
