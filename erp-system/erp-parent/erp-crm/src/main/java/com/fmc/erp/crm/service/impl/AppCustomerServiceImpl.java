package com.fmc.erp.crm.service.impl;

import cn.hutool.core.util.StrUtil;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.crm.constant.CrmConstants;
import com.fmc.erp.crm.constant.CrmErrorCode;
import com.fmc.erp.crm.dto.app.AppUpdateProfileDTO;
import com.fmc.erp.crm.entity.CustomerEntity;
import com.fmc.erp.crm.enums.CustomerStatusEnum;
import com.fmc.erp.crm.enums.CustomerTypeEnum;
import com.fmc.erp.crm.mapper.CustomerMapper;
import com.fmc.erp.crm.service.IAppCustomerService;
import com.fmc.erp.crm.vo.app.AppCustomerProfileVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * C端客户服务实现类
 * <p>
 * 提供C端客户自助管理相关业务操作实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppCustomerServiceImpl implements IAppCustomerService {

    private final CustomerMapper customerMapper;

    @Override
    public AppCustomerProfileVO getProfile(Long customerId) {
        log.info("获取客户信息: customerId={}", customerId);

        CustomerEntity entity = customerMapper.selectById(customerId);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(Long customerId, AppUpdateProfileDTO dto) {
        log.info("更新客户信息: customerId={}", customerId);

        CustomerEntity entity = customerMapper.selectById(customerId);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        // 只允许修改部分字段
        if (StrUtil.isNotBlank(dto.getPhone())) {
            entity.setPhone(dto.getPhone());
        }
        if (StrUtil.isNotBlank(dto.getEmail())) {
            entity.setEmail(dto.getEmail());
        }
        // contactName 暂不存储到CustomerEntity（CustomerEntity没有该字段）
        // 如需存储，可考虑扩展CustomerEntity或使用其他方式

        customerMapper.updateById(entity);

        log.info("更新客户信息成功: customerId={}", customerId);
    }

    /**
     * 转换为VO
     *
     * @param entity 客户实体
     * @return 客户信息VO
     */
    private AppCustomerProfileVO convertToVO(CustomerEntity entity) {
        AppCustomerProfileVO vo = new AppCustomerProfileVO();
        BeanUtils.copyProperties(entity, vo);
        
        // 设置ID
        vo.setCustomerId(entity.getId());
        
        // 设置名称字段
        vo.setCustomerTypeName(CustomerTypeEnum.getNameByCode(entity.getCustomerType()));
        vo.setStatusName(CustomerStatusEnum.getNameByCode(entity.getStatus()));
        
        // 计算可用信用额度
        vo.setAvailableCredit(entity.getAvailableCredit());
        
        // avatar字段暂时返回null（CustomerEntity中没有该字段）
        vo.setAvatar(null);
        
        return vo;
    }
}
