package com.fmc.erp.basics.service;

import com.fmc.erp.basics.dto.ProductCreateDTO;
import com.fmc.erp.basics.dto.ProductQueryDTO;
import com.fmc.erp.basics.dto.ProductUpdateDTO;
import com.fmc.erp.basics.vo.ProductDetailVO;
import com.fmc.erp.basics.vo.ProductVO;
import com.fmc.erp.basics.vo.app.AppProductDetailVO;
import com.fmc.erp.basics.vo.app.AppProductVO;
import com.fmc.erp.common.domain.PageResult;

import java.util.List;

/**
 * 商品服务接口
 * <p>
 * 提供商品的增删改查及状态管理功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IProductService {

    /**
     * 分页查询商品列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<ProductVO> pageProducts(ProductQueryDTO queryDTO);

    /**
     * 根据ID查询商品详情
     * <p>
     * 包含商品基本信息及关联的SKU列表
     * </p>
     *
     * @param id 商品ID
     * @return 商品详情
     */
    ProductDetailVO getProductById(Long id);

    /**
     * 创建商品
     * <p>
     * 创建商品时会自动创建默认SKU
     * </p>
     *
     * @param dto 创建DTO
     * @return 商品VO
     */
    ProductVO createProduct(ProductCreateDTO dto);

    /**
     * 更新商品
     *
     * @param dto 更新DTO
     * @return 商品VO
     */
    ProductVO updateProduct(ProductUpdateDTO dto);

    /**
     * 删除商品
     * <p>
     * 软删除商品及其关联的所有SKU
     * </p>
     *
     * @param id 商品ID
     */
    void deleteProduct(Long id);

    /**
     * 切换商品状态
     *
     * @param id     商品ID
     * @param status 状态：1-启用 0-禁用
     */
    void toggleStatus(Long id, Integer status);

    // ==================== C端专用方法 ====================

    /**
     * C端：分页查询已上架商品列表
     * <p>
     * 只返回状态为启用（status=1）的商品
     * </p>
     *
     * @param categoryId 分类ID，可为空
     * @param keyword    搜索关键词（商品名称/编码），可为空
     * @param page       页码，从1开始
     * @param size       每页条数
     * @param sortField  排序字段： price/createdAt
     * @param sortOrder  排序方向： asc/desc
     * @return 分页结果
     */
    PageResult<AppProductVO> pageActiveProducts(Long categoryId, String keyword, int page, int size,
                                                String sortField, String sortOrder);

    /**
     * C端：查询已上架商品详情
     * <p>
     * 只返回已启用状态商品，若商品已禁用则抛出异常
     * </p>
     *
     * @param id 商品ID
     * @return 商品详情
     */
    AppProductDetailVO getActiveProductById(Long id);

    /**
     * C端：获取推荐/热销商品列表
     * <p>
     * 按创建时间倒序返回已上架商品列表
     * </p>
     *
     * @param size 返回数量，默认10，最大20
     * @return 推荐商品列表
     */
    List<AppProductVO> listRecommendProducts(int size);
}
