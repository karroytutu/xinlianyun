package com.fmc.erp.crm.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.crm.constant.CrmConstants;
import com.fmc.erp.crm.constant.CrmErrorCode;
import com.fmc.erp.crm.dto.ContactCreateDTO;
import com.fmc.erp.crm.dto.ContactUpdateDTO;
import com.fmc.erp.crm.entity.ContactEntity;
import com.fmc.erp.crm.entity.CustomerEntity;
import com.fmc.erp.crm.enums.YesNoEnum;
import com.fmc.erp.crm.mapper.ContactMapper;
import com.fmc.erp.crm.mapper.CustomerMapper;
import com.fmc.erp.crm.service.IContactService;
import com.fmc.erp.crm.vo.ContactVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 联系人服务实现类
 * <p>
 * 提供客户联系人管理相关业务操作实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContactServiceImpl implements IContactService {

    private final ContactMapper contactMapper;
    private final CustomerMapper customerMapper;

    @Override
    public List<ContactVO> listContactsByCustomerId(Long customerId) {
        log.info("查询客户联系人列表: customerId={}", customerId);
        
        List<ContactEntity> contacts = contactMapper.selectByCustomerId(customerId);
        return contacts.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ContactVO createContact(ContactCreateDTO dto) {
        log.info("创建联系人: customerId={}, contactName={}", dto.getCustomerId(), dto.getContactName());

        // 1. 校验客户存在
        CustomerEntity customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null || customer.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        // 2. 创建联系人实体
        ContactEntity entity = new ContactEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setCustomerName(customer.getCustomerName());
        
        // 设置默认值
        if (entity.getIsDefault() == null) {
            entity.setIsDefault(CrmConstants.NOT_DEFAULT);
        }
        if (entity.getIsDecisionMaker() == null) {
            entity.setIsDecisionMaker(CrmConstants.NOT_DECISION_MAKER);
        }
        entity.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        // 3. 如果设置为默认联系人，先清除其他默认联系人
        if (CrmConstants.IS_DEFAULT == entity.getIsDefault()) {
            contactMapper.clearDefaultByCustomerId(dto.getCustomerId());
        }

        // 4. 保存联系人
        contactMapper.insert(entity);

        log.info("创建联系人成功: id={}, customerId={}", entity.getId(), dto.getCustomerId());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ContactVO updateContact(ContactUpdateDTO dto) {
        log.info("更新联系人: id={}", dto.getId());

        // 1. 校验联系人存在
        ContactEntity entity = contactMapper.selectById(dto.getId());
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CONTACT_NOT_FOUND, CrmErrorCode.MSG_CONTACT_NOT_FOUND);
        }

        // 2. 更新字段
        if (StrUtil.isNotBlank(dto.getContactName())) {
            entity.setContactName(dto.getContactName());
        }
        if (dto.getPosition() != null) {
            entity.setPosition(dto.getPosition());
        }
        if (dto.getPhone() != null) {
            entity.setPhone(dto.getPhone());
        }
        if (dto.getMobile() != null) {
            entity.setMobile(dto.getMobile());
        }
        if (dto.getEmail() != null) {
            entity.setEmail(dto.getEmail());
        }
        if (dto.getWechat() != null) {
            entity.setWechat(dto.getWechat());
        }
        if (dto.getIsDefault() != null) {
            // 如果设置为默认联系人，先清除其他默认联系人
            if (CrmConstants.IS_DEFAULT == dto.getIsDefault()) {
                contactMapper.clearDefaultByCustomerId(entity.getCustomerId());
            }
            entity.setIsDefault(dto.getIsDefault());
        }
        if (dto.getIsDecisionMaker() != null) {
            entity.setIsDecisionMaker(dto.getIsDecisionMaker());
        }
        if (dto.getRemark() != null) {
            entity.setRemark(dto.getRemark());
        }

        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        contactMapper.updateById(entity);

        log.info("更新联系人成功: id={}", dto.getId());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteContact(Long id) {
        log.info("删除联系人: id={}", id);

        // 1. 校验联系人存在
        ContactEntity entity = contactMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CONTACT_NOT_FOUND, CrmErrorCode.MSG_CONTACT_NOT_FOUND);
        }

        // 2. 校验是否为默认联系人
        if (CrmConstants.IS_DEFAULT == entity.getIsDefault()) {
            throw new BizException(CrmErrorCode.CONTACT_IS_DEFAULT, CrmErrorCode.MSG_CONTACT_IS_DEFAULT);
        }

        // 3. 软删除联系人
        entity.setIsDeleted(CrmConstants.IS_DELETED);
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        contactMapper.updateById(entity);

        log.info("删除联系人成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultContact(Long id) {
        log.info("设置默认联系人: id={}", id);

        // 1. 校验联系人存在
        ContactEntity entity = contactMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CONTACT_NOT_FOUND, CrmErrorCode.MSG_CONTACT_NOT_FOUND);
        }

        // 2. 如果已经是默认联系人，无需操作
        if (CrmConstants.IS_DEFAULT == entity.getIsDefault()) {
            return;
        }

        // 3. 先清除该客户其他联系人的默认标记
        contactMapper.clearDefaultByCustomerId(entity.getCustomerId());

        // 4. 设置当前联系人为默认
        entity.setIsDefault(CrmConstants.IS_DEFAULT);
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        contactMapper.updateById(entity);

        log.info("设置默认联系人成功: id={}, customerId={}", id, entity.getCustomerId());
    }

    /**
     * 转换为联系人VO
     *
     * @param entity 联系人实体
     * @return 联系人VO
     */
    private ContactVO convertToVO(ContactEntity entity) {
        ContactVO vo = new ContactVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setIsDefaultName(YesNoEnum.getNameByCode(entity.getIsDefault()));
        vo.setIsDecisionMakerName(YesNoEnum.getNameByCode(entity.getIsDecisionMaker()));
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }
}
