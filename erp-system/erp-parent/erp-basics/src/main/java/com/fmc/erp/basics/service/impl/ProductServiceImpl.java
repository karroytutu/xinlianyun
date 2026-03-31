package com.fmc.erp.basics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.basics.constant.BasicsErrorCode;
import com.fmc.erp.basics.dto.ProductCreateDTO;
import com.fmc.erp.basics.dto.ProductQueryDTO;
import com.fmc.erp.basics.dto.ProductUpdateDTO;
import com.fmc.erp.basics.entity.ProductCategoryEntity;
import com.fmc.erp.basics.entity.ProductEntity;
import com.fmc.erp.basics.entity.ProductSkuEntity;
import com.fmc.erp.basics.mapper.ProductCategoryMapper;
import com.fmc.erp.basics.mapper.ProductMapper;
import com.fmc.erp.basics.mapper.ProductSkuMapper;
import com.fmc.erp.basics.service.IProductService;
import com.fmc.erp.basics.vo.ProductDetailVO;
import com.fmc.erp.basics.vo.ProductSkuVO;
import com.fmc.erp.basics.vo.ProductVO;
import com.fmc.erp.basics.vo.app.AppProductDetailVO;
import com.fmc.erp.basics.vo.app.AppProductSkuVO;
import com.fmc.erp.basics.vo.app.AppProductVO;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 * <p>
 * 提供商品的增删改查及状态管理功能实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements IProductService {

    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final ProductCategoryMapper productCategoryMapper;

    @Override
    public PageResult<ProductVO> pageProducts(ProductQueryDTO queryDTO) {
        // 构建查询条件
        LambdaQueryWrapper<ProductEntity> wrapper = new LambdaQueryWrapper<>();
        
        // 商品编码精确查询
        if (StringUtils.hasText(queryDTO.getProductCode())) {
            wrapper.eq(ProductEntity::getProductCode, queryDTO.getProductCode());
        }
        
        // 商品名称模糊查询
        if (StringUtils.hasText(queryDTO.getProductName())) {
            wrapper.like(ProductEntity::getProductName, queryDTO.getProductName());
        }
        
        // 分类ID筛选
        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(ProductEntity::getCategoryId, queryDTO.getCategoryId());
        }
        
        // 品牌筛选
        if (StringUtils.hasText(queryDTO.getBrand())) {
            wrapper.eq(ProductEntity::getBrand, queryDTO.getBrand());
        }
        
        // 状态筛选
        if (queryDTO.getStatus() != null) {
            wrapper.eq(ProductEntity::getStatus, queryDTO.getStatus());
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(ProductEntity::getCreatedAt);
        
        // 执行分页查询
        Page<ProductEntity> page = productMapper.selectPage(queryDTO.toPage(), wrapper);
        
        // 转换为VO列表
        List<ProductVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, page.getTotal(), page.getSize(), page.getCurrent());
    }

    @Override
    public ProductDetailVO getProductById(Long id) {
        // 查询商品
        ProductEntity entity = productMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.PRODUCT_NOT_FOUND, BasicsErrorCode.MSG_PRODUCT_NOT_FOUND);
        }
        
        // 查询该商品下所有SKU
        LambdaQueryWrapper<ProductSkuEntity> skuWrapper = new LambdaQueryWrapper<>();
        skuWrapper.eq(ProductSkuEntity::getProductId, id)
                .orderByDesc(ProductSkuEntity::getIsDefault)
                .orderByAsc(ProductSkuEntity::getId);
        List<ProductSkuEntity> skuList = productSkuMapper.selectList(skuWrapper);
        
        // 构建详情VO
        ProductDetailVO detailVO = new ProductDetailVO();
        BeanUtils.copyProperties(entity, detailVO);
        
        // 设置SKU列表
        List<ProductSkuVO> skuVOList = skuList.stream()
                .map(this::convertSkuToVO)
                .collect(Collectors.toList());
        detailVO.setSkuList(skuVOList);
        
        return detailVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVO createProduct(ProductCreateDTO dto) {
        // 校验商品编码唯一性
        LambdaQueryWrapper<ProductEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductEntity::getProductCode, dto.getProductCode());
        if (productMapper.selectCount(wrapper) > 0) {
            throw new BizException(BasicsErrorCode.PRODUCT_CODE_EXISTS, BasicsErrorCode.MSG_PRODUCT_CODE_EXISTS);
        }
        
        // 创建商品实体
        ProductEntity entity = new ProductEntity();
        BeanUtils.copyProperties(dto, entity);
        
        // 处理分类
        if (dto.getCategoryId() != null) {
            ProductCategoryEntity category = productCategoryMapper.selectById(dto.getCategoryId());
            if (category == null) {
                throw new BizException(BasicsErrorCode.PRODUCT_CATEGORY_INVALID, BasicsErrorCode.MSG_PRODUCT_CATEGORY_INVALID);
            }
            entity.setCategoryName(category.getCategoryName());
        }
        
        // 默认启用状态
        entity.setStatus(1);
        
        // 保存商品
        productMapper.insert(entity);
        
        // 自动创建默认SKU
        ProductSkuEntity defaultSku = new ProductSkuEntity();
        defaultSku.setSkuCode(dto.getProductCode() + "-default");
        defaultSku.setSkuName(dto.getProductName());
        defaultSku.setProductId(entity.getId());
        defaultSku.setProductCode(entity.getProductCode());
        defaultSku.setProductName(entity.getProductName());
        defaultSku.setUnit(dto.getBaseUnit());
        defaultSku.setSalePrice(dto.getDefaultPrice());
        defaultSku.setCostPrice(dto.getCostPrice());
        defaultSku.setIsDefault(1);
        defaultSku.setStatus(1);
        productSkuMapper.insert(defaultSku);
        
        log.info("创建商品成功: id={}, productCode={}", entity.getId(), entity.getProductCode());
        
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVO updateProduct(ProductUpdateDTO dto) {
        // 查询商品
        ProductEntity entity = productMapper.selectById(dto.getId());
        if (entity == null) {
            throw new BizException(BasicsErrorCode.PRODUCT_NOT_FOUND, BasicsErrorCode.MSG_PRODUCT_NOT_FOUND);
        }
        
        // 更新字段
        if (dto.getProductName() != null) {
            entity.setProductName(dto.getProductName());
        }
        if (dto.getCategoryId() != null) {
            // 查询分类并冗余名称
            ProductCategoryEntity category = productCategoryMapper.selectById(dto.getCategoryId());
            if (category == null) {
                throw new BizException(BasicsErrorCode.PRODUCT_CATEGORY_INVALID, BasicsErrorCode.MSG_PRODUCT_CATEGORY_INVALID);
            }
            entity.setCategoryId(dto.getCategoryId());
            entity.setCategoryName(category.getCategoryName());
        }
        if (dto.getBrand() != null) {
            entity.setBrand(dto.getBrand());
        }
        if (dto.getOrigin() != null) {
            entity.setOrigin(dto.getOrigin());
        }
        if (dto.getBaseUnit() != null) {
            entity.setBaseUnit(dto.getBaseUnit());
        }
        if (dto.getDefaultPrice() != null) {
            entity.setDefaultPrice(dto.getDefaultPrice());
        }
        if (dto.getCostPrice() != null) {
            entity.setCostPrice(dto.getCostPrice());
        }
        if (dto.getImageUrl() != null) {
            entity.setImageUrl(dto.getImageUrl());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getRemark() != null) {
            entity.setRemark(dto.getRemark());
        }
        
        // 保存更新
        productMapper.updateById(entity);
        
        log.info("更新商品成功: id={}", entity.getId());
        
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProduct(Long id) {
        // 查询商品
        ProductEntity entity = productMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.PRODUCT_NOT_FOUND, BasicsErrorCode.MSG_PRODUCT_NOT_FOUND);
        }
        
        // 软删除商品
        productMapper.deleteById(id);
        
        // 软删除该商品下所有SKU
        LambdaUpdateWrapper<ProductSkuEntity> skuUpdateWrapper = new LambdaUpdateWrapper<>();
        skuUpdateWrapper.eq(ProductSkuEntity::getProductId, id)
                .set(ProductSkuEntity::getIsDeleted, 1);
        productSkuMapper.update(null, skuUpdateWrapper);
        
        log.info("删除商品成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        // 查询商品
        ProductEntity entity = productMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.PRODUCT_NOT_FOUND, BasicsErrorCode.MSG_PRODUCT_NOT_FOUND);
        }
        
        // 更新状态
        entity.setStatus(status);
        productMapper.updateById(entity);
        
        log.info("切换商品状态成功: id={}, status={}", id, status);
    }

    /**
     * 转换商品实体为VO
     *
     * @param entity 商品实体
     * @return 商品VO
     */
    private ProductVO convertToVO(ProductEntity entity) {
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    /**
     * 转换SKU实体为VO
     *
     * @param entity SKU实体
     * @return SKU VO
     */
    private ProductSkuVO convertSkuToVO(ProductSkuEntity entity) {
        ProductSkuVO vo = new ProductSkuVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    // ==================== C端专用方法 ====================

    @Override
    public PageResult<AppProductVO> pageActiveProducts(Long categoryId, String keyword, int page, int size,
                                                       String sortField, String sortOrder) {
        LambdaQueryWrapper<ProductEntity> wrapper = new LambdaQueryWrapper<>();
        // 只返回已启用商品
        wrapper.eq(ProductEntity::getStatus, 1);

        if (categoryId != null) {
            wrapper.eq(ProductEntity::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(ProductEntity::getProductName, keyword)
                    .or().like(ProductEntity::getProductCode, keyword));
        }

        // 排序处理
        boolean isAsc = !"desc".equalsIgnoreCase(sortOrder);
        if ("price".equalsIgnoreCase(sortField)) {
            if (isAsc) {
                wrapper.orderByAsc(ProductEntity::getDefaultPrice);
            } else {
                wrapper.orderByDesc(ProductEntity::getDefaultPrice);
            }
        } else {
            // 默认按创建时间倒序
            wrapper.orderByDesc(ProductEntity::getCreatedAt);
        }

        Page<ProductEntity> pageResult = productMapper.selectPage(new Page<>(page, size), wrapper);

        List<AppProductVO> voList = pageResult.getRecords().stream()
                .map(this::convertToAppProductVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, pageResult.getTotal(), pageResult.getSize(), pageResult.getCurrent());
    }

    @Override
    public AppProductDetailVO getActiveProductById(Long id) {
        ProductEntity entity = productMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.PRODUCT_NOT_FOUND, BasicsErrorCode.MSG_PRODUCT_NOT_FOUND);
        }
        // 商品已禁用
        if (entity.getStatus() == null || entity.getStatus() != 1) {
            throw new BizException(BasicsErrorCode.PRODUCT_NOT_FOUND, "商品已下架");
        }

        // 查询已启用的SKU列表
        LambdaQueryWrapper<ProductSkuEntity> skuWrapper = new LambdaQueryWrapper<>();
        skuWrapper.eq(ProductSkuEntity::getProductId, id)
                .eq(ProductSkuEntity::getStatus, 1)
                .orderByDesc(ProductSkuEntity::getIsDefault)
                .orderByAsc(ProductSkuEntity::getId);
        List<ProductSkuEntity> skuList = productSkuMapper.selectList(skuWrapper);

        AppProductDetailVO detailVO = new AppProductDetailVO();
        detailVO.setId(entity.getId());
        detailVO.setProductCode(entity.getProductCode());
        detailVO.setProductName(entity.getProductName());
        detailVO.setCategoryId(entity.getCategoryId());
        detailVO.setCategoryName(entity.getCategoryName());
        detailVO.setBrand(entity.getBrand());
        detailVO.setOrigin(entity.getOrigin());
        detailVO.setMainImage(entity.getImageUrl());
        detailVO.setDescription(entity.getDescription());
        detailVO.setStatus(entity.getStatus());
        detailVO.setCreatedAt(entity.getCreatedAt());

        // 图片列表（当前只有单张主图）
        if (StringUtils.hasText(entity.getImageUrl())) {
            detailVO.setImages(java.util.Collections.singletonList(entity.getImageUrl()));
        } else {
            detailVO.setImages(java.util.Collections.emptyList());
        }

        // SKU列表
        List<AppProductSkuVO> appSkuList = skuList.stream()
                .map(this::convertToAppSkuVO)
                .collect(Collectors.toList());
        detailVO.setSkuList(appSkuList);

        // 默认SKU和价格区间
        if (!appSkuList.isEmpty()) {
            AppProductSkuVO defaultSku = appSkuList.stream()
                    .filter(s -> Integer.valueOf(1).equals(s.getIsDefault()))
                    .findFirst()
                    .orElse(appSkuList.get(0));
            detailVO.setDefaultSku(defaultSku);

            java.math.BigDecimal minPrice = appSkuList.stream()
                    .map(AppProductSkuVO::getSalePrice)
                    .filter(p -> p != null)
                    .min(java.math.BigDecimal::compareTo)
                    .orElse(entity.getDefaultPrice());
            java.math.BigDecimal maxPrice = appSkuList.stream()
                    .map(AppProductSkuVO::getSalePrice)
                    .filter(p -> p != null)
                    .max(java.math.BigDecimal::compareTo)
                    .orElse(entity.getDefaultPrice());
            detailVO.setMinPrice(minPrice);
            detailVO.setMaxPrice(maxPrice);
        } else {
            detailVO.setMinPrice(entity.getDefaultPrice());
            detailVO.setMaxPrice(entity.getDefaultPrice());
        }

        detailVO.setIsHot(false);
        detailVO.setIsNew(false);
        detailVO.setSalesCount(0);

        return detailVO;
    }

    @Override
    public List<AppProductVO> listRecommendProducts(int size) {
        int limit = Math.min(size, 20);
        LambdaQueryWrapper<ProductEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductEntity::getStatus, 1)
                .orderByDesc(ProductEntity::getCreatedAt)
                .last("LIMIT " + limit);
        List<ProductEntity> products = productMapper.selectList(wrapper);
        return products.stream()
                .map(this::convertToAppProductVO)
                .collect(Collectors.toList());
    }

    /**
     * 将商品实体转换为 C端 VO
     */
    private AppProductVO convertToAppProductVO(ProductEntity entity) {
        AppProductVO vo = new AppProductVO();
        vo.setId(entity.getId());
        vo.setProductCode(entity.getProductCode());
        vo.setProductName(entity.getProductName());
        vo.setCategoryId(entity.getCategoryId());
        vo.setCategoryName(entity.getCategoryName());
        vo.setMainImage(entity.getImageUrl());
        vo.setMinPrice(entity.getDefaultPrice());
        vo.setMaxPrice(entity.getDefaultPrice());
        vo.setSalesCount(0);
        vo.setIsHot(false);
        vo.setIsNew(false);

        // 查询默认SKU
        LambdaQueryWrapper<ProductSkuEntity> skuWrapper = new LambdaQueryWrapper<>();
        skuWrapper.eq(ProductSkuEntity::getProductId, entity.getId())
                .eq(ProductSkuEntity::getIsDefault, 1)
                .eq(ProductSkuEntity::getStatus, 1)
                .last("LIMIT 1");
        ProductSkuEntity defaultSkuEntity = productSkuMapper.selectOne(skuWrapper);
        if (defaultSkuEntity != null) {
            vo.setDefaultSku(convertToAppSkuVO(defaultSkuEntity));
            vo.setMinPrice(defaultSkuEntity.getSalePrice());
            vo.setMaxPrice(defaultSkuEntity.getSalePrice());
        }

        return vo;
    }

    /**
     * 将SKU实体转换为 C端 SKU VO
     */
    private AppProductSkuVO convertToAppSkuVO(ProductSkuEntity entity) {
        AppProductSkuVO vo = new AppProductSkuVO();
        vo.setId(entity.getId());
        vo.setSkuCode(entity.getSkuCode());
        vo.setSkuName(entity.getSkuName());
        vo.setSpec(entity.getSpec());
        vo.setUnit(entity.getUnit());
        vo.setBarcode(entity.getBarcode());
        vo.setSalePrice(entity.getSalePrice());
        vo.setIsDefault(entity.getIsDefault());
        return vo;
    }
}
