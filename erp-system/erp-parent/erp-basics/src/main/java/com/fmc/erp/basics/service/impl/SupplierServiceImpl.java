package com.fmc.erp.basics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.basics.constant.BasicsErrorCode;
import com.fmc.erp.basics.dto.SupplierCreateDTO;
import com.fmc.erp.basics.dto.SupplierQueryDTO;
import com.fmc.erp.basics.dto.SupplierUpdateDTO;
import com.fmc.erp.basics.entity.SupplierEntity;
import com.fmc.erp.basics.mapper.SupplierMapper;
import com.fmc.erp.basics.service.ISupplierService;
import com.fmc.erp.basics.vo.SupplierVO;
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
 * 供应商服务实现类
 * <p>
 * 提供供应商的增删改查及状态管理功能实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements ISupplierService {

    private final SupplierMapper supplierMapper;

    @Override
    public PageResult<SupplierVO> pageSuppliers(SupplierQueryDTO queryDTO) {
        // 构建查询条件
        LambdaQueryWrapper<SupplierEntity> wrapper = new LambdaQueryWrapper<>();
        
        // 供应商编码精确查询
        if (StringUtils.hasText(queryDTO.getSupplierCode())) {
            wrapper.eq(SupplierEntity::getSupplierCode, queryDTO.getSupplierCode());
        }
        
        // 供应商名称模糊查询
        if (StringUtils.hasText(queryDTO.getSupplierName())) {
            wrapper.like(SupplierEntity::getSupplierName, queryDTO.getSupplierName());
        }
        
        // 供应商等级筛选
        if (queryDTO.getSupplierLevel() != null) {
            wrapper.eq(SupplierEntity::getSupplierLevel, queryDTO.getSupplierLevel());
        }
        
        // 状态筛选
        if (queryDTO.getStatus() != null) {
            wrapper.eq(SupplierEntity::getStatus, queryDTO.getStatus());
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(SupplierEntity::getCreatedAt);
        
        // 执行分页查询
        Page<SupplierEntity> page = supplierMapper.selectPage(queryDTO.toPage(), wrapper);
        
        // 转换为VO列表
        List<SupplierVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, page.getTotal(), page.getSize(), page.getCurrent());
    }

    @Override
    public SupplierVO getSupplierById(Long id) {
        // 查询供应商
        SupplierEntity entity = supplierMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.SUPPLIER_NOT_FOUND, BasicsErrorCode.MSG_SUPPLIER_NOT_FOUND);
        }
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SupplierVO createSupplier(SupplierCreateDTO dto) {
        // 校验供应商编码唯一性
        LambdaQueryWrapper<SupplierEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierEntity::getSupplierCode, dto.getSupplierCode());
        if (supplierMapper.selectCount(wrapper) > 0) {
            throw new BizException(BasicsErrorCode.SUPPLIER_CODE_EXISTS, BasicsErrorCode.MSG_SUPPLIER_CODE_EXISTS);
        }
        
        // 创建供应商实体
        SupplierEntity entity = new SupplierEntity();
        BeanUtils.copyProperties(dto, entity);
        
        // 设置默认值
        entity.setStatus(1);  // 默认启用
        if (entity.getSupplierLevel() == null) {
            entity.setSupplierLevel(3);  // 默认三级
        }
        if (entity.getPaymentDays() == null) {
            entity.setPaymentDays(15);  // 默认账期15天
        }
        
        // 保存
        supplierMapper.insert(entity);
        
        log.info("创建供应商成功: id={}, supplierCode={}", entity.getId(), entity.getSupplierCode());
        
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SupplierVO updateSupplier(SupplierUpdateDTO dto) {
        // 查询供应商
        SupplierEntity entity = supplierMapper.selectById(dto.getId());
        if (entity == null) {
            throw new BizException(BasicsErrorCode.SUPPLIER_NOT_FOUND, BasicsErrorCode.MSG_SUPPLIER_NOT_FOUND);
        }
        
        // 更新字段
        if (dto.getSupplierName() != null) {
            entity.setSupplierName(dto.getSupplierName());
        }
        if (dto.getSupplierLevel() != null) {
            entity.setSupplierLevel(dto.getSupplierLevel());
        }
        if (dto.getContact() != null) {
            entity.setContact(dto.getContact());
        }
        if (dto.getPhone() != null) {
            entity.setPhone(dto.getPhone());
        }
        if (dto.getEmail() != null) {
            entity.setEmail(dto.getEmail());
        }
        if (dto.getAddress() != null) {
            entity.setAddress(dto.getAddress());
        }
        if (dto.getBankName() != null) {
            entity.setBankName(dto.getBankName());
        }
        if (dto.getBankAccount() != null) {
            entity.setBankAccount(dto.getBankAccount());
        }
        if (dto.getTaxNo() != null) {
            entity.setTaxNo(dto.getTaxNo());
        }
        if (dto.getPaymentDays() != null) {
            entity.setPaymentDays(dto.getPaymentDays());
        }
        if (dto.getCreditLimit() != null) {
            entity.setCreditLimit(dto.getCreditLimit());
        }
        if (dto.getRemark() != null) {
            entity.setRemark(dto.getRemark());
        }
        
        // 保存更新
        supplierMapper.updateById(entity);
        
        log.info("更新供应商成功: id={}", entity.getId());
        
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSupplier(Long id) {
        // 查询供应商
        SupplierEntity entity = supplierMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.SUPPLIER_NOT_FOUND, BasicsErrorCode.MSG_SUPPLIER_NOT_FOUND);
        }
        
        // 软删除
        supplierMapper.deleteById(id);
        
        log.info("删除供应商成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        // 查询供应商
        SupplierEntity entity = supplierMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.SUPPLIER_NOT_FOUND, BasicsErrorCode.MSG_SUPPLIER_NOT_FOUND);
        }
        
        // 更新状态
        entity.setStatus(status);
        supplierMapper.updateById(entity);
        
        log.info("切换供应商状态成功: id={}, status={}", id, status);
    }

    /**
     * 转换供应商实体为VO
     *
     * @param entity 供应商实体
     * @return 供应商VO
     */
    private SupplierVO convertToVO(SupplierEntity entity) {
        SupplierVO vo = new SupplierVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
