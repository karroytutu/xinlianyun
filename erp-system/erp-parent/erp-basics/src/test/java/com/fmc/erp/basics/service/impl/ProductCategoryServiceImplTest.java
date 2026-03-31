package com.fmc.erp.basics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.basics.constant.BasicsErrorCode;
import com.fmc.erp.basics.dto.CategoryCreateDTO;
import com.fmc.erp.basics.dto.CategoryUpdateDTO;
import com.fmc.erp.basics.entity.ProductCategoryEntity;
import com.fmc.erp.basics.entity.ProductEntity;
import com.fmc.erp.basics.mapper.ProductCategoryMapper;
import com.fmc.erp.basics.mapper.ProductMapper;
import com.fmc.erp.basics.vo.ProductCategoryTreeVO;
import com.fmc.erp.basics.vo.ProductCategoryVO;
import com.fmc.erp.common.exception.BizException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 商品分类服务单元测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class ProductCategoryServiceImplTest {

    @Mock
    private ProductCategoryMapper productCategoryMapper;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductCategoryServiceImpl productCategoryService;

    @Test
    @DisplayName("shouldCreateCategorySuccessfully - 正常创建分类")
    void shouldCreateCategorySuccessfully() {
        // given
        CategoryCreateDTO dto = new CategoryCreateDTO();
        dto.setCategoryCode("CAT001");
        dto.setCategoryName("饮料");
        dto.setParentId(null);
        dto.setSortOrder(1);

        // 模拟编码不存在
        when(productCategoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        // 模拟插入成功
        when(productCategoryMapper.insert(any(ProductCategoryEntity.class))).thenAnswer(invocation -> {
            ProductCategoryEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return 1;
        });

        // when
        ProductCategoryVO result = productCategoryService.createCategory(dto);

        // then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("CAT001", result.getCategoryCode());
        assertEquals("饮料", result.getCategoryName());
        assertEquals("/", result.getParentPath());
        assertEquals(1, result.getLevel());
        assertEquals(1, result.getStatus());
        verify(productCategoryMapper).selectCount(any(LambdaQueryWrapper.class));
        verify(productCategoryMapper).insert(any(ProductCategoryEntity.class));
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenCategoryExceedsMaxLevel - 超过3级时抛异常")
    void shouldThrowExceptionWhenCategoryExceedsMaxLevel() {
        // given
        // 创建3级分类的父分类（level=3）
        ProductCategoryEntity parentLevel3 = new ProductCategoryEntity();
        parentLevel3.setId(3L);
        parentLevel3.setCategoryCode("CAT003");
        parentLevel3.setCategoryName("碳酸饮料");
        parentLevel3.setParentPath("/1/2/");
        parentLevel3.setLevel(3);

        CategoryCreateDTO dto = new CategoryCreateDTO();
        dto.setCategoryCode("CAT004");
        dto.setCategoryName("可乐");
        dto.setParentId(3L); // 尝试创建4级分类

        // 模拟编码不存在
        when(productCategoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        // 模拟父分类存在
        when(productCategoryMapper.selectById(3L)).thenReturn(parentLevel3);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> productCategoryService.createCategory(dto));
        assertEquals(BasicsErrorCode.CATEGORY_LEVEL_EXCEEDED, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_CATEGORY_LEVEL_EXCEEDED, exception.getMessage());
        verify(productCategoryMapper, never()).insert(any());
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenCategoryCodeDuplicate - 编码重复时抛异常")
    void shouldThrowExceptionWhenCategoryCodeDuplicate() {
        // given
        CategoryCreateDTO dto = new CategoryCreateDTO();
        dto.setCategoryCode("CAT001");
        dto.setCategoryName("饮料");

        // 模拟编码已存在
        when(productCategoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> productCategoryService.createCategory(dto));
        assertEquals(BasicsErrorCode.CATEGORY_CODE_EXISTS, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_CATEGORY_CODE_EXISTS, exception.getMessage());
        verify(productCategoryMapper).selectCount(any(LambdaQueryWrapper.class));
        verify(productCategoryMapper, never()).insert(any());
    }

    @Test
    @DisplayName("shouldDeleteCategorySuccessfully - 正常删除分类")
    void shouldDeleteCategorySuccessfully() {
        // given
        Long categoryId = 1L;
        ProductCategoryEntity entity = new ProductCategoryEntity();
        entity.setId(categoryId);
        entity.setCategoryCode("CAT001");
        entity.setCategoryName("饮料");

        when(productCategoryMapper.selectById(categoryId)).thenReturn(entity);
        when(productCategoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(productMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(productCategoryMapper.deleteById(categoryId)).thenReturn(1);

        // when
        productCategoryService.deleteCategory(categoryId);

        // then
        verify(productCategoryMapper).selectById(categoryId);
        verify(productCategoryMapper).selectCount(any(LambdaQueryWrapper.class));
        verify(productMapper).selectCount(any(LambdaQueryWrapper.class));
        verify(productCategoryMapper).deleteById(categoryId);
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenDeleteCategoryWithChildren - 有子分类时不允许删除")
    void shouldThrowExceptionWhenDeleteCategoryWithChildren() {
        // given
        Long categoryId = 1L;
        ProductCategoryEntity entity = new ProductCategoryEntity();
        entity.setId(categoryId);
        entity.setCategoryCode("CAT001");
        entity.setCategoryName("饮料");

        when(productCategoryMapper.selectById(categoryId)).thenReturn(entity);
        // 模拟存在子分类
        when(productCategoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(2L);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> productCategoryService.deleteCategory(categoryId));
        assertEquals(BasicsErrorCode.CATEGORY_HAS_CHILDREN, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_CATEGORY_HAS_CHILDREN, exception.getMessage());
        verify(productCategoryMapper, never()).deleteById(any());
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenDeleteCategoryWithProducts - 有商品时不允许删除")
    void shouldThrowExceptionWhenDeleteCategoryWithProducts() {
        // given
        Long categoryId = 1L;
        ProductCategoryEntity entity = new ProductCategoryEntity();
        entity.setId(categoryId);
        entity.setCategoryCode("CAT001");
        entity.setCategoryName("饮料");

        when(productCategoryMapper.selectById(categoryId)).thenReturn(entity);
        // 模拟没有子分类
        when(productCategoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        // 模拟有关联商品
        when(productMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(5L);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> productCategoryService.deleteCategory(categoryId));
        assertEquals(BasicsErrorCode.CATEGORY_HAS_PRODUCTS, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_CATEGORY_HAS_PRODUCTS, exception.getMessage());
        verify(productCategoryMapper, never()).deleteById(any());
    }

    @Test
    @DisplayName("shouldBuildCategoryTreeCorrectly - 树形结构正确")
    void shouldBuildCategoryTreeCorrectly() {
        // given
        ProductCategoryEntity root = new ProductCategoryEntity();
        root.setId(1L);
        root.setCategoryCode("CAT001");
        root.setCategoryName("食品饮料");
        root.setParentId(null);
        root.setParentPath("/");
        root.setLevel(1);
        root.setSortOrder(1);

        ProductCategoryEntity child1 = new ProductCategoryEntity();
        child1.setId(2L);
        child1.setCategoryCode("CAT002");
        child1.setCategoryName("饮料");
        child1.setParentId(1L);
        child1.setParentPath("/1/");
        child1.setLevel(2);
        child1.setSortOrder(1);

        ProductCategoryEntity child2 = new ProductCategoryEntity();
        child2.setId(3L);
        child2.setCategoryCode("CAT003");
        child2.setCategoryName("零食");
        child2.setParentId(1L);
        child2.setParentPath("/1/");
        child2.setLevel(2);
        child2.setSortOrder(2);

        ProductCategoryEntity grandChild = new ProductCategoryEntity();
        grandChild.setId(4L);
        grandChild.setCategoryCode("CAT004");
        grandChild.setCategoryName("碳酸饮料");
        grandChild.setParentId(2L);
        grandChild.setParentPath("/1/2/");
        grandChild.setLevel(3);
        grandChild.setSortOrder(1);

        List<ProductCategoryEntity> allCategories = Arrays.asList(root, child1, child2, grandChild);
        when(productCategoryMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(allCategories);

        // when
        List<ProductCategoryTreeVO> result = productCategoryService.getCategoryTree();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("食品饮料", result.get(0).getCategoryName());
        assertEquals(2, result.get(0).getChildren().size());
        
        // 验证饮料下有碳酸饮料
        ProductCategoryTreeVO drinkCat = result.get(0).getChildren().stream()
                .filter(vo -> "饮料".equals(vo.getCategoryName()))
                .findFirst()
                .orElse(null);
        assertNotNull(drinkCat);
        assertEquals(1, drinkCat.getChildren().size());
        assertEquals("碳酸饮料", drinkCat.getChildren().get(0).getCategoryName());
    }

    @Test
    @DisplayName("shouldCreateChildCategorySuccessfully - 正常创建子分类")
    void shouldCreateChildCategorySuccessfully() {
        // given
        CategoryCreateDTO dto = new CategoryCreateDTO();
        dto.setCategoryCode("CAT002");
        dto.setCategoryName("饮料");
        dto.setParentId(1L);

        ProductCategoryEntity parent = new ProductCategoryEntity();
        parent.setId(1L);
        parent.setCategoryCode("CAT001");
        parent.setCategoryName("食品饮料");
        parent.setParentPath("/");
        parent.setLevel(1);

        // 模拟编码不存在
        when(productCategoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        // 模拟父分类存在
        when(productCategoryMapper.selectById(1L)).thenReturn(parent);
        // 模拟插入成功
        when(productCategoryMapper.insert(any(ProductCategoryEntity.class))).thenAnswer(invocation -> {
            ProductCategoryEntity entity = invocation.getArgument(0);
            entity.setId(2L);
            return 1;
        });

        // when
        ProductCategoryVO result = productCategoryService.createCategory(dto);

        // then
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("CAT002", result.getCategoryCode());
        assertEquals("/1/", result.getParentPath());
        assertEquals(2, result.getLevel());
        verify(productCategoryMapper).selectById(1L);
        verify(productCategoryMapper).insert(any(ProductCategoryEntity.class));
    }

    @Test
    @DisplayName("shouldCreateThirdLevelCategorySuccessfully - 正常创建3级分类")
    void shouldCreateThirdLevelCategorySuccessfully() {
        // given
        CategoryCreateDTO dto = new CategoryCreateDTO();
        dto.setCategoryCode("CAT003");
        dto.setCategoryName("碳酸饮料");
        dto.setParentId(2L);

        ProductCategoryEntity parent = new ProductCategoryEntity();
        parent.setId(2L);
        parent.setCategoryCode("CAT002");
        parent.setCategoryName("饮料");
        parent.setParentPath("/1/");
        parent.setLevel(2);

        // 模拟编码不存在
        when(productCategoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        // 模拟父分类存在
        when(productCategoryMapper.selectById(2L)).thenReturn(parent);
        // 模拟插入成功
        when(productCategoryMapper.insert(any(ProductCategoryEntity.class))).thenAnswer(invocation -> {
            ProductCategoryEntity entity = invocation.getArgument(0);
            entity.setId(3L);
            return 1;
        });

        // when
        ProductCategoryVO result = productCategoryService.createCategory(dto);

        // then
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals("/1/2/", result.getParentPath());
        assertEquals(3, result.getLevel()); // 3级分类是允许的
        verify(productCategoryMapper).insert(any(ProductCategoryEntity.class));
    }

    @Test
    @DisplayName("shouldGetCategoryByIdSuccessfully - 根据ID获取分类成功")
    void shouldGetCategoryByIdSuccessfully() {
        // given
        Long categoryId = 1L;
        ProductCategoryEntity entity = new ProductCategoryEntity();
        entity.setId(categoryId);
        entity.setCategoryCode("CAT001");
        entity.setCategoryName("饮料");
        entity.setLevel(1);
        entity.setStatus(1);

        when(productCategoryMapper.selectById(categoryId)).thenReturn(entity);

        // when
        ProductCategoryVO result = productCategoryService.getCategoryById(categoryId);

        // then
        assertNotNull(result);
        assertEquals(categoryId, result.getId());
        assertEquals("CAT001", result.getCategoryCode());
        assertEquals("饮料", result.getCategoryName());
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenCategoryNotFound - 分类不存在时抛异常")
    void shouldThrowExceptionWhenCategoryNotFound() {
        // given
        Long categoryId = 999L;
        when(productCategoryMapper.selectById(categoryId)).thenReturn(null);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> productCategoryService.getCategoryById(categoryId));
        assertEquals(BasicsErrorCode.CATEGORY_NOT_FOUND, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_CATEGORY_NOT_FOUND, exception.getMessage());
    }

    @Test
    @DisplayName("shouldUpdateCategorySuccessfully - 正常更新分类")
    void shouldUpdateCategorySuccessfully() {
        // given
        CategoryUpdateDTO dto = new CategoryUpdateDTO();
        dto.setId(1L);
        dto.setCategoryName("饮料饮品");
        dto.setSortOrder(2);
        dto.setRemark("更新备注");

        ProductCategoryEntity existingEntity = new ProductCategoryEntity();
        existingEntity.setId(1L);
        existingEntity.setCategoryCode("CAT001");
        existingEntity.setCategoryName("饮料");
        existingEntity.setLevel(1);

        when(productCategoryMapper.selectById(1L)).thenReturn(existingEntity);
        when(productCategoryMapper.updateById(any(ProductCategoryEntity.class))).thenReturn(1);

        // when
        ProductCategoryVO result = productCategoryService.updateCategory(dto);

        // then
        assertNotNull(result);
        assertEquals("饮料饮品", result.getCategoryName());
        assertEquals(2, result.getSortOrder());
        assertEquals("更新备注", result.getRemark());
        verify(productCategoryMapper).updateById(any(ProductCategoryEntity.class));
    }

    @Test
    @DisplayName("shouldToggleCategoryStatusSuccessfully - 切换分类状态成功")
    void shouldToggleCategoryStatusSuccessfully() {
        // given
        Long categoryId = 1L;
        Integer newStatus = 0;

        ProductCategoryEntity entity = new ProductCategoryEntity();
        entity.setId(categoryId);
        entity.setCategoryCode("CAT001");
        entity.setCategoryName("饮料");
        entity.setStatus(1);

        when(productCategoryMapper.selectById(categoryId)).thenReturn(entity);
        when(productCategoryMapper.updateById(any(ProductCategoryEntity.class))).thenReturn(1);

        // when
        productCategoryService.toggleStatus(categoryId, newStatus);

        // then
        assertEquals(newStatus, entity.getStatus());
        verify(productCategoryMapper).updateById(entity);
    }

    @Test
    @DisplayName("shouldReturnEmptyTreeWhenNoCategories - 无分类时返回空列表")
    void shouldReturnEmptyTreeWhenNoCategories() {
        // given
        when(productCategoryMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        // when
        List<ProductCategoryTreeVO> result = productCategoryService.getCategoryTree();

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("shouldGetChildrenByParentId - 根据父ID获取子分类树")
    void shouldGetChildrenByParentId() {
        // given
        Long parentId = 1L;

        ProductCategoryEntity child1 = new ProductCategoryEntity();
        child1.setId(2L);
        child1.setCategoryCode("CAT002");
        child1.setCategoryName("饮料");
        child1.setParentId(1L);
        child1.setParentPath("/1/");
        child1.setLevel(2);
        child1.setSortOrder(1);

        ProductCategoryEntity child2 = new ProductCategoryEntity();
        child2.setId(3L);
        child2.setCategoryCode("CAT003");
        child2.setCategoryName("零食");
        child2.setParentId(1L);
        child2.setParentPath("/1/");
        child2.setLevel(2);
        child2.setSortOrder(2);

        List<ProductCategoryEntity> children = Arrays.asList(child1, child2);
        when(productCategoryMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(children)
                .thenReturn(children); // 第二次调用返回所有分类

        // when
        List<ProductCategoryTreeVO> result = productCategoryService.getChildrenByParentId(parentId);

        // then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenCreateWithParentNotFound - 父分类不存在时抛异常")
    void shouldThrowExceptionWhenCreateWithParentNotFound() {
        // given
        CategoryCreateDTO dto = new CategoryCreateDTO();
        dto.setCategoryCode("CAT002");
        dto.setCategoryName("饮料");
        dto.setParentId(999L);

        // 模拟编码不存在
        when(productCategoryMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        // 模拟父分类不存在
        when(productCategoryMapper.selectById(999L)).thenReturn(null);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> productCategoryService.createCategory(dto));
        assertEquals(BasicsErrorCode.CATEGORY_NOT_FOUND, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_CATEGORY_NOT_FOUND, exception.getMessage());
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenUpdateCategoryNotFound - 更新不存在的分类抛异常")
    void shouldThrowExceptionWhenUpdateCategoryNotFound() {
        // given
        CategoryUpdateDTO dto = new CategoryUpdateDTO();
        dto.setId(999L);
        dto.setCategoryName("新名称");

        when(productCategoryMapper.selectById(999L)).thenReturn(null);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> productCategoryService.updateCategory(dto));
        assertEquals(BasicsErrorCode.CATEGORY_NOT_FOUND, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_CATEGORY_NOT_FOUND, exception.getMessage());
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenDeleteCategoryNotFound - 删除不存在的分类抛异常")
    void shouldThrowExceptionWhenDeleteCategoryNotFound() {
        // given
        Long categoryId = 999L;
        when(productCategoryMapper.selectById(categoryId)).thenReturn(null);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> productCategoryService.deleteCategory(categoryId));
        assertEquals(BasicsErrorCode.CATEGORY_NOT_FOUND, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_CATEGORY_NOT_FOUND, exception.getMessage());
    }
}
