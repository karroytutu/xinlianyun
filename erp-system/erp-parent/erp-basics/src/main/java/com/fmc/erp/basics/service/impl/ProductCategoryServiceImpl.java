package com.fmc.erp.basics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.basics.constant.BasicsErrorCode;
import com.fmc.erp.basics.dto.CategoryCreateDTO;
import com.fmc.erp.basics.dto.CategoryUpdateDTO;
import com.fmc.erp.basics.entity.ProductCategoryEntity;
import com.fmc.erp.basics.entity.ProductEntity;
import com.fmc.erp.basics.mapper.ProductCategoryMapper;
import com.fmc.erp.basics.mapper.ProductMapper;
import com.fmc.erp.basics.service.IProductCategoryService;
import com.fmc.erp.basics.vo.ProductCategoryTreeVO;
import com.fmc.erp.basics.vo.ProductCategoryVO;
import com.fmc.erp.basics.vo.app.AppCategoryTreeVO;
import com.fmc.erp.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductCategoryServiceImpl implements IProductCategoryService {

    private final ProductCategoryMapper productCategoryMapper;
    private final ProductMapper productMapper;

    @Override
    public List<ProductCategoryTreeVO> getCategoryTree() {
        LambdaQueryWrapper<ProductCategoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ProductCategoryEntity::getSortOrder);
        List<ProductCategoryEntity> allCategories = productCategoryMapper.selectList(wrapper);
        if (allCategories.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, List<ProductCategoryEntity>> parentMap = allCategories.stream()
                .collect(Collectors.groupingBy(cat -> cat.getParentId() != null ? cat.getParentId() : 0L));
        return buildCategoryTree(parentMap, 0L);
    }

    @Override
    public List<ProductCategoryTreeVO> getChildrenByParentId(Long parentId) {
        LambdaQueryWrapper<ProductCategoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategoryEntity::getParentId, parentId)
                .orderByAsc(ProductCategoryEntity::getSortOrder);
        List<ProductCategoryEntity> children = productCategoryMapper.selectList(wrapper);
        if (children.isEmpty()) {
            return new ArrayList<>();
        }
        // 获取所有子树需要的记录
        LambdaQueryWrapper<ProductCategoryEntity> allWrapper = new LambdaQueryWrapper<>();
        allWrapper.orderByAsc(ProductCategoryEntity::getSortOrder);
        List<ProductCategoryEntity> allCategories = productCategoryMapper.selectList(allWrapper);
        Map<Long, List<ProductCategoryEntity>> parentMap = allCategories.stream()
                .collect(Collectors.groupingBy(cat -> cat.getParentId() != null ? cat.getParentId() : 0L));
        return buildCategoryTree(parentMap, parentId);
    }

    @Override
    public ProductCategoryVO getCategoryById(Long id) {
        ProductCategoryEntity entity = productCategoryMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.CATEGORY_NOT_FOUND, BasicsErrorCode.MSG_CATEGORY_NOT_FOUND);
        }
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductCategoryVO createCategory(CategoryCreateDTO dto) {
        // 1. 校验categoryCode唯一
        LambdaQueryWrapper<ProductCategoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategoryEntity::getCategoryCode, dto.getCategoryCode());
        if (productCategoryMapper.selectCount(wrapper) > 0) {
            throw new BizException(BasicsErrorCode.CATEGORY_CODE_EXISTS, BasicsErrorCode.MSG_CATEGORY_CODE_EXISTS);
        }

        // 2. 如果指定了parentId，校验父分类存在
        String parentPath = "/";
        Integer level = 1;
        if (dto.getParentId() != null && dto.getParentId() > 0) {
            ProductCategoryEntity parent = productCategoryMapper.selectById(dto.getParentId());
            if (parent == null) {
                throw new BizException(BasicsErrorCode.CATEGORY_NOT_FOUND, BasicsErrorCode.MSG_CATEGORY_NOT_FOUND);
            }
            parentPath = parent.getParentPath() + dto.getParentId() + "/";
            level = parent.getLevel() + 1;
        }

        // 3. 关键校验：level不能超过3（即最多3级分类）
        if (level > 3) {
            throw new BizException(BasicsErrorCode.CATEGORY_LEVEL_EXCEEDED, BasicsErrorCode.MSG_CATEGORY_LEVEL_EXCEEDED);
        }

        // 4. 创建实体
        ProductCategoryEntity entity = new ProductCategoryEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setParentPath(parentPath);
        entity.setLevel(level);
        entity.setStatus(1);

        productCategoryMapper.insert(entity);
        log.info("创建商品分类成功: categoryCode={}, categoryName={}", dto.getCategoryCode(), dto.getCategoryName());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductCategoryVO updateCategory(CategoryUpdateDTO dto) {
        // 1. 校验分类存在
        ProductCategoryEntity entity = productCategoryMapper.selectById(dto.getId());
        if (entity == null) {
            throw new BizException(BasicsErrorCode.CATEGORY_NOT_FOUND, BasicsErrorCode.MSG_CATEGORY_NOT_FOUND);
        }

        // 2. 逐字段更新
        if (dto.getCategoryName() != null) {
            entity.setCategoryName(dto.getCategoryName());
        }
        if (dto.getSortOrder() != null) {
            entity.setSortOrder(dto.getSortOrder());
        }
        if (dto.getRemark() != null) {
            entity.setRemark(dto.getRemark());
        }

        productCategoryMapper.updateById(entity);
        log.info("更新商品分类成功: id={}", dto.getId());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        // 1. 校验分类存在
        ProductCategoryEntity entity = productCategoryMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.CATEGORY_NOT_FOUND, BasicsErrorCode.MSG_CATEGORY_NOT_FOUND);
        }

        // 2. 校验没有子分类
        LambdaQueryWrapper<ProductCategoryEntity> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(ProductCategoryEntity::getParentId, id);
        if (productCategoryMapper.selectCount(childWrapper) > 0) {
            throw new BizException(BasicsErrorCode.CATEGORY_HAS_CHILDREN, BasicsErrorCode.MSG_CATEGORY_HAS_CHILDREN);
        }

        // 3. 校验没有关联商品
        LambdaQueryWrapper<ProductEntity> productWrapper = new LambdaQueryWrapper<>();
        productWrapper.eq(ProductEntity::getCategoryId, id);
        if (productMapper.selectCount(productWrapper) > 0) {
            throw new BizException(BasicsErrorCode.CATEGORY_HAS_PRODUCTS, BasicsErrorCode.MSG_CATEGORY_HAS_PRODUCTS);
        }

        productCategoryMapper.deleteById(id);
        log.info("删除商品分类成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        // 1. 校验分类存在
        ProductCategoryEntity entity = productCategoryMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.CATEGORY_NOT_FOUND, BasicsErrorCode.MSG_CATEGORY_NOT_FOUND);
        }

        // 2. 更新状态
        entity.setStatus(status);
        productCategoryMapper.updateById(entity);
        log.info("切换商品分类状态成功: id={}, status={}", id, status);
    }

    /**
     * 递归构建分类树
     */
    private List<ProductCategoryTreeVO> buildCategoryTree(Map<Long, List<ProductCategoryEntity>> parentMap, Long parentId) {
        List<ProductCategoryEntity> children = parentMap.get(parentId);
        if (children == null || children.isEmpty()) {
            return new ArrayList<>();
        }
        return children.stream().map(cat -> {
            ProductCategoryTreeVO vo = new ProductCategoryTreeVO();
            BeanUtils.copyProperties(cat, vo);
            vo.setChildren(buildCategoryTree(parentMap, cat.getId()));
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 转换为VO
     */
    private ProductCategoryVO convertToVO(ProductCategoryEntity entity) {
        ProductCategoryVO vo = new ProductCategoryVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    // ==================== C端专用方法 ====================

    @Override
    public List<AppCategoryTreeVO> getActiveCategoryTree() {
        // 只查询已启用的分类
        LambdaQueryWrapper<ProductCategoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategoryEntity::getStatus, 1)
                .orderByAsc(ProductCategoryEntity::getSortOrder);
        List<ProductCategoryEntity> allCategories = productCategoryMapper.selectList(wrapper);
        if (allCategories.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, List<ProductCategoryEntity>> parentMap = allCategories.stream()
                .collect(Collectors.groupingBy(cat -> cat.getParentId() != null ? cat.getParentId() : 0L));
        return buildAppCategoryTree(parentMap, 0L);
    }

    /**
     * 递归构建 C端分类树
     */
    private List<AppCategoryTreeVO> buildAppCategoryTree(Map<Long, List<ProductCategoryEntity>> parentMap, Long parentId) {
        List<ProductCategoryEntity> children = parentMap.get(parentId);
        if (children == null || children.isEmpty()) {
            return new ArrayList<>();
        }
        return children.stream().map(cat -> {
            AppCategoryTreeVO vo = new AppCategoryTreeVO();
            vo.setId(cat.getId());
            vo.setCategoryName(cat.getCategoryName());
            vo.setCategoryCode(cat.getCategoryCode());
            vo.setParentId(cat.getParentId());
            vo.setSortOrder(cat.getSortOrder());
            // icon 字段当前实体中没有，暂时用remark字段存储图标URL（后续扩展）
            vo.setIcon(null);
            vo.setChildren(buildAppCategoryTree(parentMap, cat.getId()));
            return vo;
        }).collect(Collectors.toList());
    }
}
