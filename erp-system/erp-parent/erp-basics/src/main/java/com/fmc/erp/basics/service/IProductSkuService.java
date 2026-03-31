package com.fmc.erp.basics.service;

import com.fmc.erp.basics.dto.ProductSkuCreateDTO;
import com.fmc.erp.basics.dto.ProductSkuUpdateDTO;
import com.fmc.erp.basics.vo.ProductSkuVO;

import java.util.List;

/**
 * 商品SKU服务接口
 * <p>
 * 提供商品SKU的增删改查及状态管理功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IProductSkuService {

    /**
     * 根据商品ID查询SKU列表
     *
     * @param productId 商品ID
     * @return SKU列表
     */
    List<ProductSkuVO> listByProductId(Long productId);

    /**
     * 根据ID查询SKU详情
     *
     * @param id SKU ID
     * @return SKU详情
     */
    ProductSkuVO getSkuById(Long id);

    /**
     * 根据条形码查询SKU
     *
     * @param barcode 条形码
     * @return SKU详情
     */
    ProductSkuVO getSkuByBarcode(String barcode);

    /**
     * 创建SKU
     *
     * @param dto 创建DTO
     * @return SKU详情
     */
    ProductSkuVO createSku(ProductSkuCreateDTO dto);

    /**
     * 更新SKU
     *
     * @param dto 更新DTO
     * @return SKU详情
     */
    ProductSkuVO updateSku(ProductSkuUpdateDTO dto);

    /**
     * 删除SKU
     * <p>
     * 默认SKU不允许删除
     * </p>
     *
     * @param id SKU ID
     */
    void deleteSku(Long id);

    /**
     * 切换SKU状态
     *
     * @param id     SKU ID
     * @param status 状态：1-启用 0-禁用
     */
    void toggleStatus(Long id, Integer status);
}
