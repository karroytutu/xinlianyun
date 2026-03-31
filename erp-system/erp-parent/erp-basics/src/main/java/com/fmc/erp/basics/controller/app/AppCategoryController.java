package com.fmc.erp.basics.controller.app;

import com.fmc.erp.basics.service.IProductCategoryService;
import com.fmc.erp.basics.vo.app.AppCategoryTreeVO;
import com.fmc.erp.common.domain.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C端商品分类控制器
 * <p>
 * 提供小程序商城商品分类浏览接口，无需B端权限注解
 * C端鉴权由网关 AppAuthGlobalFilter 统一处理
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/app/categories")
@RequiredArgsConstructor
public class AppCategoryController {

    private final IProductCategoryService productCategoryService;

    /**
     * 获取商品分类列表（树形结构）
     * <p>
     * 只返回已启用的分类
     * </p>
     *
     * @return 分类树列表
     */
    @GetMapping
    public Result<List<AppCategoryTreeVO>> listCategories() {
        log.info("C端查询商品分类列表");
        List<AppCategoryTreeVO> categories = productCategoryService.getActiveCategoryTree();
        return Result.success("查询成功", categories);
    }
}
