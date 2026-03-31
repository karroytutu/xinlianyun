package com.fmc.erp.basics.controller;

import com.fmc.erp.basics.dto.ProductCreateDTO;
import com.fmc.erp.basics.dto.ProductQueryDTO;
import com.fmc.erp.basics.dto.ProductUpdateDTO;
import com.fmc.erp.basics.service.IProductService;
import com.fmc.erp.basics.service.IProductSkuService;
import com.fmc.erp.basics.vo.ProductDetailVO;
import com.fmc.erp.basics.vo.ProductSkuVO;
import com.fmc.erp.basics.vo.ProductVO;
import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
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
 * 商品控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/basics/products")
@RequiredArgsConstructor
public class ProductController {

    private final IProductService productService;
    private final IProductSkuService productSkuService;

    /**
     * 分页查询商品列表
     *
     * @param queryDTO 查询条件
     * @return 商品分页列表
     */
    @GetMapping
    @RequirePermission("basics:product:list")
    public Result<PageResult<ProductVO>> pageProducts(ProductQueryDTO queryDTO) {
        log.info("分页查询商品列表请求，page: {}, size: {}", queryDTO.getPage(), queryDTO.getSize());
        PageResult<ProductVO> pageResult = productService.pageProducts(queryDTO);
        return Result.success("查询成功", pageResult);
    }

    /**
     * 根据ID查询商品详情
     *
     * @param id 商品ID
     * @return 商品详情
     */
    @GetMapping("/{id}")
    @RequirePermission("basics:product:query")
    public Result<ProductDetailVO> getProductById(@PathVariable Long id) {
        log.info("查询商品详情请求，id: {}", id);
        ProductDetailVO product = productService.getProductById(id);
        return Result.success("查询成功", product);
    }

    /**
     * 查询商品SKU列表
     *
     * @param id 商品ID
     * @return SKU列表
     */
    @GetMapping("/{id}/skus")
    @RequirePermission("basics:product:query")
    public Result<List<ProductSkuVO>> listSkusByProductId(@PathVariable Long id) {
        log.info("查询商品SKU列表请求，productId: {}", id);
        List<ProductSkuVO> skus = productSkuService.listByProductId(id);
        return Result.success("查询成功", skus);
    }

    /**
     * 创建商品
     *
     * @param dto 商品创建DTO
     * @return 创建后的商品信息
     */
    @PostMapping
    @RequirePermission("basics:product:create")
    @OperationLog(module = "商品管理", operation = "创建商品", logParams = true)
    public Result<ProductVO> createProduct(@Valid @RequestBody ProductCreateDTO dto) {
        log.info("创建商品请求，productCode: {}", dto.getProductCode());
        ProductVO product = productService.createProduct(dto);
        return Result.success("创建成功", product);
    }

    /**
     * 更新商品
     *
     * @param id  商品ID
     * @param dto 商品更新DTO
     * @return 更新后的商品信息
     */
    @PutMapping("/{id}")
    @RequirePermission("basics:product:update")
    @OperationLog(module = "商品管理", operation = "更新商品", logParams = true)
    public Result<ProductVO> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductUpdateDTO dto) {
        log.info("更新商品请求，id: {}", id);
        dto.setId(id);
        ProductVO product = productService.updateProduct(dto);
        return Result.success("更新成功", product);
    }

    /**
     * 删除商品
     *
     * @param id 商品ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("basics:product:delete")
    @OperationLog(module = "商品管理", operation = "删除商品")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        log.info("删除商品请求，id: {}", id);
        productService.deleteProduct(id);
        return Result.success("删除成功", null);
    }

    /**
     * 切换商品状态
     *
     * @param id     商品ID
     * @param status 状态
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @RequirePermission("basics:product:update")
    @OperationLog(module = "商品管理", operation = "切换商品状态")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("切换商品状态请求，id: {}, status: {}", id, status);
        productService.toggleStatus(id, status);
        return Result.success("操作成功", null);
    }
}
