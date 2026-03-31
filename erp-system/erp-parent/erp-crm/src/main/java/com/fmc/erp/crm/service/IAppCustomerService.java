package com.fmc.erp.crm.service;

import com.fmc.erp.crm.dto.app.AppUpdateProfileDTO;
import com.fmc.erp.crm.vo.app.AppCustomerProfileVO;

/**
 * C端客户服务接口
 * <p>
 * 提供C端客户自助管理相关业务操作
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IAppCustomerService {

    /**
     * 获取客户信息
     *
     * @param customerId 客户ID
     * @return 客户信息
     */
    AppCustomerProfileVO getProfile(Long customerId);

    /**
     * 更新客户信息
     * <p>
     * 客户只能修改部分字段：phone, email, avatar, contactName
     * </p>
     *
     * @param customerId 客户ID
     * @param dto        更新DTO
     */
    void updateProfile(Long customerId, AppUpdateProfileDTO dto);
}
