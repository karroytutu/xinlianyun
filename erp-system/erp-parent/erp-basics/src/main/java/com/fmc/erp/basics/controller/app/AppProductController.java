package com.fmc.erp.basics.controller.app;

import com.fmc.erp.basics.service.IProductService;
import com.fmc.erp.basics.vo.app.AppProductDetailVO;
import com.fmc.erp.basics.vo.app.AppProductVO;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C端商品控制器
 * <p>
 * 提供小程序商城商品浏览相关只读接口，无需B端权限注解
 * C端鉴权由网关 AppAuthGlobalFilter 统一处理
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/app/products")
@RequiredArgsConstructor
public class AppProductController {

    private final IProductService productService;

    /**
     * 分页查询商品列表
     * <p>
     * 只返回已上架（status=1）的商品，支持分类筛选和关键词搜索
     * </p>
     *
     * @param categoryId 分类ID（可选）
     * @param keyword    搜索关键词（商品名称/编码，可选）
     * @param page       页码，从1开始，默认1
     * @param size       每页条数，默认10，最大50
     * @param sortField  排序字段：price/createdAt，默认createdAt
     * @param sortOrder  排序方向：asc/desc，默认desc
     * @return 分页商品列表
     */
    @GetMapping
    public Result<PageResult<AppProductVO>> pageProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortField,
            @RequestParam(defaultValue = "desc") String sortOrder) {
        log.info("C端查询商品列表, categoryId={}, keyword={}, page={}, size={}", categoryId, keyword, page, size);
        // 限制size最大为50
        int actualSize = Math.min(size, 50);
        PageResult<AppProductVO> result = productService.pageActiveProducts(
                categoryId, keyword, page, actualSize, sortField, sortOrder);
        return Result.success("查询成功", result);
    }

    /**
     * 查询推荐商品列表
     * <p>
     * 路径 /app/products/recommend 需要在 /{id} 之前声明，避免被路径变量匹配
     * </p>
     *
     * @param size 返回数量，默认10，最大20
     * @return 推荐商品列表
     */
    @GetMapping("/recommend")
    public Result<List<AppProductVO>> listRecommendProducts(
            @RequestParam(defaultValue = "10") int size) {
        log.info("C端查询推荐商品列表, size={}", size);
        int actualSize = Math.min(size, 20);
        List<AppProductVO> products = productService.listRecommendProducts(actualSize);
        return Result.success("查询成功", products);
    }

    /**
     * 查询商品详情
     * <p>
     * 包含SKU列表、价格区间、库存状态；只返回已上架商品
     * </p>
     *
     * @param id 商品ID
     * @return 商品详情
     */
    @GetMapping("/{id}")
    public Result<AppProductDetailVO> getProductDetail(@PathVariable Long id) {
        log.info("C端查询商品详情, id={}", id);
        AppProductDetailVO detail = productService.getActiveProductById(id);
        return Result.success("查询成功", detail);
    }
}
