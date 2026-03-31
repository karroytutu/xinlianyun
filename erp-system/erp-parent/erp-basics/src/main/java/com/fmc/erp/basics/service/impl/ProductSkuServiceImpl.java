package com.fmc.erp.basics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fmc.erp.basics.constant.BasicsErrorCode;
import com.fmc.erp.basics.dto.ProductSkuCreateDTO;
import com.fmc.erp.basics.dto.ProductSkuUpdateDTO;
import com.fmc.erp.basics.entity.ProductEntity;
import com.fmc.erp.basics.entity.ProductSkuEntity;
import com.fmc.erp.basics.mapper.ProductMapper;
import com.fmc.erp.basics.mapper.ProductSkuMapper;
import com.fmc.erp.basics.service.IProductSkuService;
import com.fmc.erp.basics.vo.ProductSkuVO;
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
 * 商品SKU服务实现类
 * <p>
 * 提供商品SKU的增删改查及状态管理功能实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSkuServiceImpl implements IProductSkuService {

    private final ProductSkuMapper productSkuMapper;
    private final ProductMapper productMapper;

    @Override
    public List<ProductSkuVO> listByProductId(Long productId) {
        LambdaQueryWrapper<ProductSkuEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductSkuEntity::getProductId, productId)
                .orderByDesc(ProductSkuEntity::getIsDefault)
                .orderByAsc(ProductSkuEntity::getId);
        List<ProductSkuEntity> list = productSkuMapper.selectList(wrapper);
        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public ProductSkuVO getSkuById(Long id) {
        ProductSkuEntity entity = productSkuMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.SKU_NOT_FOUND, BasicsErrorCode.MSG_SKU_NOT_FOUND);
        }
        return convertToVO(entity);
    }

    @Override
    public ProductSkuVO getSkuByBarcode(String barcode) {
        if (!StringUtils.hasText(barcode)) {
            throw new BizException(BasicsErrorCode.SKU_NOT_FOUND, BasicsErrorCode.MSG_SKU_NOT_FOUND);
        }
        
        LambdaQueryWrapper<ProductSkuEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductSkuEntity::getBarcode, barcode);
        ProductSkuEntity entity = productSkuMapper.selectOne(wrapper);
        
        if (entity == null) {
            throw new BizException(BasicsErrorCode.SKU_NOT_FOUND, BasicsErrorCode.MSG_SKU_NOT_FOUND);
        }
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductSkuVO createSku(ProductSkuCreateDTO dto) {
        // 校验SKU编码唯一性
        LambdaQueryWrapper<ProductSkuEntity> codeWrapper = new LambdaQueryWrapper<>();
        codeWrapper.eq(ProductSkuEntity::getSkuCode, dto.getSkuCode());
        if (productSkuMapper.selectCount(codeWrapper) > 0) {
            throw new BizException(BasicsErrorCode.SKU_CODE_EXISTS, BasicsErrorCode.MSG_SKU_CODE_EXISTS);
        }
        
        // 校验条形码唯一性
        if (StringUtils.hasText(dto.getBarcode())) {
            LambdaQueryWrapper<ProductSkuEntity> barcodeWrapper = new LambdaQueryWrapper<>();
            barcodeWrapper.eq(ProductSkuEntity::getBarcode, dto.getBarcode());
            if (productSkuMapper.selectCount(barcodeWrapper) > 0) {
                throw new BizException(BasicsErrorCode.SKU_BARCODE_EXISTS, BasicsErrorCode.MSG_SKU_BARCODE_EXISTS);
            }
        }
        
        // 校验商品存在
        ProductEntity product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BizException(BasicsErrorCode.SKU_PRODUCT_NOT_FOUND, BasicsErrorCode.MSG_SKU_PRODUCT_NOT_FOUND);
        }
        
        // 如果设置为默认SKU，先将该商品下其他SKU的isDefault设为0
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            LambdaUpdateWrapper<ProductSkuEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ProductSkuEntity::getProductId, dto.getProductId())
                    .set(ProductSkuEntity::getIsDefault, 0);
            productSkuMapper.update(null, updateWrapper);
        }
        
        // 创建SKU实体
        ProductSkuEntity entity = new ProductSkuEntity();
        BeanUtils.copyProperties(dto, entity);
        
        // 冗余商品信息
        entity.setProductCode(product.getProductCode());
        entity.setProductName(product.getProductName());
        
        // 默认状态
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        
        // 默认非默认SKU
        if (entity.getIsDefault() == null) {
            entity.setIsDefault(0);
        }
        
        // 保存
        productSkuMapper.insert(entity);
        
        log.info("创建SKU成功: id={}, skuCode={}", entity.getId(), entity.getSkuCode());
        
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductSkuVO updateSku(ProductSkuUpdateDTO dto) {
        // 查询SKU
        ProductSkuEntity entity = productSkuMapper.selectById(dto.getId());
        if (entity == null) {
            throw new BizException(BasicsErrorCode.SKU_NOT_FOUND, BasicsErrorCode.MSG_SKU_NOT_FOUND);
        }
        
        // 校验条形码唯一性
        if (StringUtils.hasText(dto.getBarcode()) && !dto.getBarcode().equals(entity.getBarcode())) {
            LambdaQueryWrapper<ProductSkuEntity> barcodeWrapper = new LambdaQueryWrapper<>();
            barcodeWrapper.eq(ProductSkuEntity::getBarcode, dto.getBarcode());
            if (productSkuMapper.selectCount(barcodeWrapper) > 0) {
                throw new BizException(BasicsErrorCode.SKU_BARCODE_EXISTS, BasicsErrorCode.MSG_SKU_BARCODE_EXISTS);
            }
        }
        
        // 更新字段
        if (dto.getSkuName() != null) {
            entity.setSkuName(dto.getSkuName());
        }
        if (dto.getSpec() != null) {
            entity.setSpec(dto.getSpec());
        }
        if (dto.getBarcode() != null) {
            entity.setBarcode(dto.getBarcode());
        }
        if (dto.getUnit() != null) {
            entity.setUnit(dto.getUnit());
        }
        if (dto.getSalePrice() != null) {
            entity.setSalePrice(dto.getSalePrice());
        }
        if (dto.getCostPrice() != null) {
            entity.setCostPrice(dto.getCostPrice());
        }
        if (dto.getRemark() != null) {
            entity.setRemark(dto.getRemark());
        }
        
        // 保存更新
        productSkuMapper.updateById(entity);
        
        log.info("更新SKU成功: id={}", entity.getId());
        
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSku(Long id) {
        // 查询SKU
        ProductSkuEntity entity = productSkuMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.SKU_NOT_FOUND, BasicsErrorCode.MSG_SKU_NOT_FOUND);
        }
        
        // 默认SKU不允许删除
        if (entity.getIsDefault() != null && entity.getIsDefault() == 1) {
            throw new BizException(BasicsErrorCode.SKU_IS_DEFAULT, BasicsErrorCode.MSG_SKU_IS_DEFAULT);
        }
        
        // 软删除
        productSkuMapper.deleteById(id);
        
        log.info("删除SKU成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        // 查询SKU
        ProductSkuEntity entity = productSkuMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.SKU_NOT_FOUND, BasicsErrorCode.MSG_SKU_NOT_FOUND);
        }
        
        // 更新状态
        entity.setStatus(status);
        productSkuMapper.updateById(entity);
        
        log.info("切换SKU状态成功: id={}, status={}", id, status);
    }

    /**
     * 转换SKU实体为VO
     *
     * @param entity SKU实体
     * @return SKU VO
     */
    private ProductSkuVO convertToVO(ProductSkuEntity entity) {
        ProductSkuVO vo = new ProductSkuVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
