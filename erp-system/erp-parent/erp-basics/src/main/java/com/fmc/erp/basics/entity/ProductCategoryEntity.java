package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品分类实体
 * <p>
 * 对应数据库表：mst_product_category
 * 用于管理商品的分类体系，支持多级树形结构
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_product_category")
public class ProductCategoryEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 分类编码
     */
    private String categoryCode;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 父分类ID
     */
    private Long parentId;

    /**
     * 父级路径（如：/1/2/3）
     */
    private String parentPath;

    /**
     * 层级深度
     */
    private Integer level;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
