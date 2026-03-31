package com.fmc.erp.crm.service;

import com.fmc.erp.crm.dto.ContactCreateDTO;
import com.fmc.erp.crm.dto.ContactUpdateDTO;
import com.fmc.erp.crm.vo.ContactVO;

import java.util.List;

/**
 * 联系人服务接口
 * <p>
 * 提供客户联系人管理相关业务操作
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IContactService {

    /**
     * 根据客户ID查询联系人列表
     *
     * @param customerId 客户ID
     * @return 联系人列表
     */
    List<ContactVO> listContactsByCustomerId(Long customerId);

    /**
     * 创建联系人
     *
     * @param dto 创建DTO
     * @return 创建后的联系人信息
     */
    ContactVO createContact(ContactCreateDTO dto);

    /**
     * 更新联系人
     *
     * @param dto 更新DTO
     * @return 更新后的联系人信息
     */
    ContactVO updateContact(ContactUpdateDTO dto);

    /**
     * 删除联系人
     *
     * @param id 联系人ID
     */
    void deleteContact(Long id);

    /**
     * 设置默认联系人
     *
     * @param id 联系人ID
     */
    void setDefaultContact(Long id);
}
