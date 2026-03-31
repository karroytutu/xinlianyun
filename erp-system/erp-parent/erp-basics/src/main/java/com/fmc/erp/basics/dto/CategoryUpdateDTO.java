package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 商品分类更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CategoryUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类ID
     */
    @NotNull(message = "分类ID不能为空")
    private Long id;

    /**
     * 分类名称
     */
    @Size(max = 100, message = "分类名称不能超过100个字符")
    private String categoryName;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
