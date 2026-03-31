package com.fmc.erp.basics.controller;

import com.fmc.erp.basics.dto.CategoryCreateDTO;
import com.fmc.erp.basics.dto.CategoryUpdateDTO;
import com.fmc.erp.basics.service.IProductCategoryService;
import com.fmc.erp.basics.vo.ProductCategoryTreeVO;
import com.fmc.erp.basics.vo.ProductCategoryVO;
import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品分类控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/basics/categories")
@RequiredArgsConstructor
public class ProductCategoryController {

    private final IProductCategoryService productCategoryService;

    /**
     * 查询分类树
     *
     * @return 分类树列表
     */
    @GetMapping("/tree")
    @RequirePermission("basics:category:list")
    public Result<List<ProductCategoryTreeVO>> getCategoryTree() {
        log.info("查询分类树请求");
        List<ProductCategoryTreeVO> tree = productCategoryService.getCategoryTree();
        return Result.success("查询成功", tree);
    }

    /**
     * 根据ID查询分类
     *
     * @param id 分类ID
     * @return 分类详情
     */
    @GetMapping("/{id}")
    @RequirePermission("basics:category:query")
    public Result<ProductCategoryVO> getCategoryById(@PathVariable Long id) {
        log.info("查询分类详情请求，id: {}", id);
        ProductCategoryVO category = productCategoryService.getCategoryById(id);
        return Result.success("查询成功", category);
    }

    /**
     * 创建分类
     *
     * @param dto 分类创建DTO
     * @return 创建后的分类信息
     */
    @PostMapping
    @RequirePermission("basics:category:create")
    @OperationLog(module = "商品分类管理", operation = "创建分类", logParams = true)
    public Result<ProductCategoryVO> createCategory(@Valid @RequestBody CategoryCreateDTO dto) {
        log.info("创建分类请求，categoryCode: {}", dto.getCategoryCode());
        ProductCategoryVO category = productCategoryService.createCategory(dto);
        return Result.success("创建成功", category);
    }

    /**
     * 更新分类
     *
     * @param id  分类ID
     * @param dto 分类更新DTO
     * @return 更新后的分类信息
     */
    @PutMapping("/{id}")
    @RequirePermission("basics:category:update")
    @OperationLog(module = "商品分类管理", operation = "更新分类", logParams = true)
    public Result<ProductCategoryVO> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryUpdateDTO dto) {
        log.info("更新分类请求，id: {}", id);
        dto.setId(id);
        ProductCategoryVO category = productCategoryService.updateCategory(dto);
        return Result.success("更新成功", category);
    }

    /**
     * 删除分类
     *
     * @param id 分类ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("basics:category:delete")
    @OperationLog(module = "商品分类管理", operation = "删除分类")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        log.info("删除分类请求，id: {}", id);
        productCategoryService.deleteCategory(id);
        return Result.success("删除成功", null);
    }

    /**
     * 切换分类状态
     *
     * @param id     分类ID
     * @param status 状态
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @RequirePermission("basics:category:update")
    @OperationLog(module = "商品分类管理", operation = "切换分类状态")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("切换分类状态请求，id: {}, status: {}", id, status);
        productCategoryService.toggleStatus(id, status);
        return Result.success("操作成功", null);
    }
}
