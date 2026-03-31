package com.fmc.erp.crm.service;

import com.fmc.erp.crm.dto.app.AppAddressDTO;
import com.fmc.erp.crm.vo.app.AppAddressVO;

import java.util.List;

/**
 * C端收货地址服务接口
 * <p>
 * 提供C端收货地址管理相关业务操作
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IAppAddressService {

    /**
     * 获取收货地址列表
     *
     * @param customerId 客户ID
     * @return 收货地址列表
     */
    List<AppAddressVO> listAddresses(Long customerId);

    /**
     * 新增收货地址
     *
     * @param customerId 客户ID
     * @param dto        地址DTO
     * @return 新增的地址ID
     */
    Long createAddress(Long customerId, AppAddressDTO dto);

    /**
     * 修改收货地址
     *
     * @param customerId 客户ID
     * @param addressId  地址ID
     * @param dto        地址DTO
     */
    void updateAddress(Long customerId, Long addressId, AppAddressDTO dto);

    /**
     * 删除收货地址（软删除）
     *
     * @param customerId 客户ID
     * @param addressId  地址ID
     */
    void deleteAddress(Long customerId, Long addressId);

    /**
     * 设为默认地址
     *
     * @param customerId 客户ID
     * @param addressId  地址ID
     */
    void setDefaultAddress(Long customerId, Long addressId);
}
