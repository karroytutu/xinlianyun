package com.fmc.erp.marketing.client;

import com.fmc.erp.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.util.List;

/**
 * 基础数据服务 Feign Client
 * <p>
 * 用于营销服务调用基础数据服务获取商品、分类等信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "basics-svc", contextId = "marketingBasicsClient")
public interface BasicsClient {

    /**
     * 根据ID查询商品信息
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/basics/internal/v1/products/{id}")
    Result<ProductDTO> getProductById(@PathVariable("id") Long id);

    /**
     * 批量查询商品信息
     *
     * @param ids 商品ID列表
     * @return 商品信息列表
     */
    @PostMapping("/basics/internal/v1/products/batch")
    Result<List<ProductDTO>> getProductsByIds(@RequestBody List<Long> ids);

    /**
     * 根据ID查询商品分类
     *
     * @param id 分类ID
     * @return 分类信息
     */
    @GetMapping("/basics/internal/v1/categories/{id}")
    Result<CategoryDTO> getCategoryById(@PathVariable("id") Long id);

    /**
     * 查询商品的分类ID路径
     *
     * @param productId 商品ID
     * @return 分类ID路径
     */
    @GetMapping("/basics/internal/v1/products/{productId}/category-path")
    Result<List<Long>> getProductCategoryPath(@PathVariable("productId") Long productId);

    /**
     * 商品信息DTO
     */
    class ProductDTO {
        private Long id;
        private String productCode;
        private String productName;
        private Long categoryId;
        private BigDecimal salePrice;
        private String status;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getProductCode() {
            return productCode;
        }

        public void setProductCode(String productCode) {
            this.productCode = productCode;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public Long getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(Long categoryId) {
            this.categoryId = categoryId;
        }

        public BigDecimal getSalePrice() {
            return salePrice;
        }

        public void setSalePrice(BigDecimal salePrice) {
            this.salePrice = salePrice;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    /**
     * 分类信息DTO
     */
    class CategoryDTO {
        private Long id;
        private String categoryCode;
        private String categoryName;
        private Long parentId;
        private String path;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getCategoryCode() {
            return categoryCode;
        }

        public void setCategoryCode(String categoryCode) {
            this.categoryCode = categoryCode;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public Long getParentId() {
            return parentId;
        }

        public void setParentId(Long parentId) {
            this.parentId = parentId;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }
    }
}
