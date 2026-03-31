package com.fmc.erp.basics.service;

import com.fmc.erp.basics.dto.CategoryCreateDTO;
import com.fmc.erp.basics.dto.CategoryUpdateDTO;
import com.fmc.erp.basics.vo.ProductCategoryTreeVO;
import com.fmc.erp.basics.vo.ProductCategoryVO;
import com.fmc.erp.basics.vo.app.AppCategoryTreeVO;

import java.util.List;

/**
 * 商品分类服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IProductCategoryService {

    /**
     * 获取分类树
     *
     * @return 分类树列表
     */
    List<ProductCategoryTreeVO> getCategoryTree();

    /**
     * 根据父分类ID获取子分类树
     *
     * @param parentId 父分类ID
     * @return 子分类树列表
     */
    List<ProductCategoryTreeVO> getChildrenByParentId(Long parentId);

    /**
     * 根据ID获取分类详情
     *
     * @param id 分类ID
     * @return 分类VO
     */
    ProductCategoryVO getCategoryById(Long id);

    /**
     * 创建分类
     *
     * @param dto 分类创建DTO
     * @return 分类VO
     */
    ProductCategoryVO createCategory(CategoryCreateDTO dto);

    /**
     * 更新分类
     *
     * @param dto 分类更新DTO
     * @return 分类VO
     */
    ProductCategoryVO updateCategory(CategoryUpdateDTO dto);

    /**
     * 删除分类
     *
     * @param id 分类ID
     */
    void deleteCategory(Long id);

    /**
     * 切换分类状态
     *
     * @param id     分类ID
     * @param status 状态：1-启用 0-禁用
     */
    void toggleStatus(Long id, Integer status);

    // ==================== C端专用方法 ====================

    /**
     * C端：获取已启用的商品分类树
     * <p>
     * 只返回状态为启用（status=1）的分类
     * </p>
     *
     * @return 已启用的分类树列表
     */
    List<AppCategoryTreeVO> getActiveCategoryTree();
}
