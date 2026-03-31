package com.fmc.erp.crm.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.crm.constant.CrmConstants;
import com.fmc.erp.crm.constant.CrmErrorCode;
import com.fmc.erp.crm.dto.app.AppAddressDTO;
import com.fmc.erp.crm.entity.CustomerAddressEntity;
import com.fmc.erp.crm.mapper.CustomerAddressMapper;
import com.fmc.erp.crm.service.IAppAddressService;
import com.fmc.erp.crm.vo.app.AppAddressVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * C端收货地址服务实现类
 * <p>
 * 提供C端收货地址管理相关业务操作实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppAddressServiceImpl implements IAppAddressService {

    /**
     * 每个客户最多允许的收货地址数量
     */
    private static final int MAX_ADDRESS_COUNT = 20;

    private final CustomerAddressMapper addressMapper;

    @Override
    public List<AppAddressVO> listAddresses(Long customerId) {
        log.info("获取收货地址列表: customerId={}", customerId);

        LambdaQueryWrapper<CustomerAddressEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CustomerAddressEntity::getCustomerId, customerId)
                .eq(CustomerAddressEntity::getIsDeleted, CrmConstants.NOT_DELETED)
                .orderByDesc(CustomerAddressEntity::getIsDefault)
                .orderByDesc(CustomerAddressEntity::getCreatedAt);

        List<CustomerAddressEntity> entities = addressMapper.selectList(wrapper);
        return entities.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAddress(Long customerId, AppAddressDTO dto) {
        log.info("新增收货地址: customerId={}", customerId);

        // 校验地址数量限制
        long count = countByCustomerId(customerId);
        if (count >= MAX_ADDRESS_COUNT) {
            throw new BizException(CrmErrorCode.ADDRESS_LIMIT_EXCEEDED, 
                    "收货地址数量已达到上限（最多" + MAX_ADDRESS_COUNT + "个）");
        }

        CustomerAddressEntity entity = new CustomerAddressEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setCustomerId(customerId);
        entity.setIsDefault(dto.getIsDefault() != null && dto.getIsDefault() ? 
                CrmConstants.IS_DEFAULT : CrmConstants.NOT_DEFAULT);
        entity.setCreatedBy(customerId);
        entity.setUpdatedBy(customerId);

        // 如果设为默认地址，先清除其他默认地址
        if (entity.getIsDefault() == CrmConstants.IS_DEFAULT) {
            addressMapper.clearDefaultAddress(customerId);
        }

        addressMapper.insert(entity);

        log.info("新增收货地址成功: customerId={}, addressId={}", customerId, entity.getId());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long customerId, Long addressId, AppAddressDTO dto) {
        log.info("修改收货地址: customerId={}, addressId={}", customerId, addressId);

        // 校验地址存在且属于当前客户
        CustomerAddressEntity entity = checkAddressOwnership(customerId, addressId);

        // 更新字段
        if (StrUtil.isNotBlank(dto.getContactName())) {
            entity.setContactName(dto.getContactName());
        }
        if (StrUtil.isNotBlank(dto.getPhone())) {
            entity.setPhone(dto.getPhone());
        }
        if (dto.getProvince() != null) {
            entity.setProvince(dto.getProvince());
        }
        if (dto.getCity() != null) {
            entity.setCity(dto.getCity());
        }
        if (dto.getDistrict() != null) {
            entity.setDistrict(dto.getDistrict());
        }
        if (StrUtil.isNotBlank(dto.getDetailAddress())) {
            entity.setDetailAddress(dto.getDetailAddress());
        }
        
        // 处理默认地址设置
        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            // 先清除其他默认地址
            addressMapper.clearDefaultAddress(customerId);
            entity.setIsDefault(CrmConstants.IS_DEFAULT);
        } else if (dto.getIsDefault() != null && !dto.getIsDefault()) {
            entity.setIsDefault(CrmConstants.NOT_DEFAULT);
        }
        
        entity.setUpdatedBy(customerId);
        addressMapper.updateById(entity);

        log.info("修改收货地址成功: customerId={}, addressId={}", customerId, addressId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long customerId, Long addressId) {
        log.info("删除收货地址: customerId={}, addressId={}", customerId, addressId);

        // 校验地址存在且属于当前客户
        CustomerAddressEntity entity = checkAddressOwnership(customerId, addressId);

        // 检查是否为默认地址
        if (entity.getIsDefault() == CrmConstants.IS_DEFAULT) {
            throw new BizException(CrmErrorCode.ADDRESS_IS_DEFAULT, 
                    "默认地址不能删除，请先设置其他地址为默认地址");
        }

        // 软删除
        entity.setIsDeleted(CrmConstants.IS_DELETED);
        entity.setUpdatedBy(customerId);
        addressMapper.updateById(entity);

        log.info("删除收货地址成功: customerId={}, addressId={}", customerId, addressId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long customerId, Long addressId) {
        log.info("设为默认地址: customerId={}, addressId={}", customerId, addressId);

        // 校验地址存在且属于当前客户
        CustomerAddressEntity entity = checkAddressOwnership(customerId, addressId);

        // 先清除其他默认地址
        addressMapper.clearDefaultAddress(customerId);

        // 设置当前地址为默认
        entity.setIsDefault(CrmConstants.IS_DEFAULT);
        entity.setUpdatedBy(customerId);
        addressMapper.updateById(entity);

        log.info("设为默认地址成功: customerId={}, addressId={}", customerId, addressId);
    }

    /**
     * 校验地址存在且属于当前客户
     *
     * @param customerId 客户ID
     * @param addressId  地址ID
     * @return 地址实体
     */
    private CustomerAddressEntity checkAddressOwnership(Long customerId, Long addressId) {
        CustomerAddressEntity entity = addressMapper.selectById(addressId);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.ADDRESS_NOT_FOUND, CrmErrorCode.MSG_ADDRESS_NOT_FOUND);
        }
        if (!entity.getCustomerId().equals(customerId)) {
            throw new BizException(CrmErrorCode.ADDRESS_NOT_BELONG_CUSTOMER, 
                    CrmErrorCode.MSG_ADDRESS_NOT_BELONG_CUSTOMER);
        }
        return entity;
    }

    /**
     * 统计客户收货地址数量
     *
     * @param customerId 客户ID
     * @return 地址数量
     */
    private long countByCustomerId(Long customerId) {
        LambdaQueryWrapper<CustomerAddressEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CustomerAddressEntity::getCustomerId, customerId)
                .eq(CustomerAddressEntity::getIsDeleted, CrmConstants.NOT_DELETED);
        return addressMapper.selectCount(wrapper);
    }

    /**
     * 转换为VO
     *
     * @param entity 地址实体
     * @return 地址VO
     */
    private AppAddressVO convertToVO(CustomerAddressEntity entity) {
        AppAddressVO vo = new AppAddressVO();
        BeanUtils.copyProperties(entity, vo);
        
        vo.setAddressId(entity.getId());
        vo.setIsDefault(entity.getIsDefault() == CrmConstants.IS_DEFAULT);
        
        // 拼接完整地址
        StringBuilder fullAddress = new StringBuilder();
        if (StrUtil.isNotBlank(entity.getProvince())) {
            fullAddress.append(entity.getProvince());
        }
        if (StrUtil.isNotBlank(entity.getCity())) {
            fullAddress.append(entity.getCity());
        }
        if (StrUtil.isNotBlank(entity.getDistrict())) {
            fullAddress.append(entity.getDistrict());
        }
        if (StrUtil.isNotBlank(entity.getDetailAddress())) {
            fullAddress.append(entity.getDetailAddress());
        }
        vo.setFullAddress(fullAddress.toString());
        
        return vo;
    }
}
