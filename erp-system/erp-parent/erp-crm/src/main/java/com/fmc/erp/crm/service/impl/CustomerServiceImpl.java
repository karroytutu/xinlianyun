package com.fmc.erp.crm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.system.UserDTO;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.crm.client.SystemInternalClient;
import com.fmc.erp.crm.constant.CrmConstants;
import com.fmc.erp.crm.constant.CrmErrorCode;
import com.fmc.erp.crm.dto.*;
import com.fmc.erp.crm.entity.ContactEntity;
import com.fmc.erp.crm.entity.CustomerEntity;
import com.fmc.erp.crm.enums.CustomerStatusEnum;
import com.fmc.erp.crm.enums.CustomerTypeEnum;
import com.fmc.erp.crm.enums.YesNoEnum;
import com.fmc.erp.crm.mapper.ContactMapper;
import com.fmc.erp.crm.mapper.CustomerMapper;
import com.fmc.erp.crm.service.ICustomerService;
import com.fmc.erp.crm.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 客户服务实现类
 * <p>
 * 提供客户管理相关业务操作实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements ICustomerService {

    private final CustomerMapper customerMapper;
    private final ContactMapper contactMapper;
    private final SystemInternalClient systemInternalClient;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 客户编码序号缓存Key前缀
     */
    private static final String CUSTOMER_CODE_SEQ_KEY = CrmConstants.CACHE_PREFIX + "code:seq:";

    @Override
    public PageResult<CustomerVO> pageCustomers(CustomerQueryDTO dto) {
        // 构建分页对象
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : CrmConstants.DEFAULT_PAGE;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : CrmConstants.DEFAULT_PAGE_SIZE;
        pageSize = Math.min(pageSize, CrmConstants.MAX_PAGE_SIZE);
        Page<CustomerEntity> page = new Page<>(pageNum, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<CustomerEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CustomerEntity::getIsDeleted, CrmConstants.NOT_DELETED);

        // 客户编码精确查询
        if (StrUtil.isNotBlank(dto.getCustomerCode())) {
            wrapper.eq(CustomerEntity::getCustomerCode, dto.getCustomerCode());
        }

        // 客户名称模糊查询
        if (StrUtil.isNotBlank(dto.getCustomerName())) {
            wrapper.like(CustomerEntity::getCustomerName, dto.getCustomerName());
        }

        // 客户类型查询
        if (dto.getCustomerType() != null) {
            wrapper.eq(CustomerEntity::getCustomerType, dto.getCustomerType());
        }

        // 状态查询
        if (dto.getStatus() != null) {
            wrapper.eq(CustomerEntity::getStatus, dto.getStatus());
        }

        // 销售员ID查询
        if (dto.getSalespersonId() != null) {
            wrapper.eq(CustomerEntity::getSalespersonId, dto.getSalespersonId());
        }

        // 城市查询
        if (StrUtil.isNotBlank(dto.getCity())) {
            wrapper.eq(CustomerEntity::getCity, dto.getCity());
        }

        // 按创建时间倒序
        wrapper.orderByDesc(CustomerEntity::getCreatedAt);

        // 执行查询
        IPage<CustomerEntity> entityPage = customerMapper.selectPage(page, wrapper);

        // 转换为VO
        List<CustomerVO> voList = entityPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, entityPage.getTotal(), entityPage.getSize(), entityPage.getCurrent());
    }

    @Override
    public CustomerDetailVO getCustomerById(Long id) {
        // 查询客户
        CustomerEntity entity = customerMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        // 转换为详情VO
        CustomerDetailVO detailVO = new CustomerDetailVO();
        BeanUtils.copyProperties(entity, detailVO);
        
        // 设置名称字段
        detailVO.setCustomerTypeName(CustomerTypeEnum.getNameByCode(entity.getCustomerType()));
        detailVO.setStatusName(CustomerStatusEnum.getNameByCode(entity.getStatus()));
        detailVO.setAvailableCredit(entity.getAvailableCredit());

        // 查询联系人列表
        List<ContactEntity> contacts = contactMapper.selectByCustomerId(id);
        List<ContactVO> contactVOList = contacts.stream()
                .map(this::convertContactToVO)
                .collect(Collectors.toList());
        detailVO.setContacts(contactVOList);

        return detailVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerVO createCustomer(CustomerCreateDTO dto) {
        log.info("创建客户: customerName={}", dto.getCustomerName());

        // 1. 校验客户编码唯一性（如果提供了编码）
        if (StrUtil.isNotBlank(dto.getCustomerCode())) {
            if (customerMapper.existsByCode(dto.getCustomerCode())) {
                throw new BizException(CrmErrorCode.CUSTOMER_CODE_EXISTS, CrmErrorCode.MSG_CUSTOMER_CODE_EXISTS);
            }
        } else {
            // 自动生成客户编码
            dto.setCustomerCode(generateCustomerCode());
        }

        // 2. 校验销售员（若指定）
        if (dto.getSalespersonId() != null) {
            Result<UserDTO> userResult = systemInternalClient.getUserById(dto.getSalespersonId());
            if (userResult == null || !userResult.isSuccess() || userResult.getData() == null) {
                throw new BizException(CrmErrorCode.SALESPERSON_NOT_FOUND, CrmErrorCode.MSG_SALESPERSON_NOT_FOUND);
            }
            // 如果未提供销售员姓名，从用户信息获取
            if (StrUtil.isBlank(dto.getSalespersonName())) {
                dto.setSalespersonName(userResult.getData().getRealName());
            }
        }

        // 3. 创建客户实体
        CustomerEntity entity = new CustomerEntity();
        BeanUtils.copyProperties(dto, entity);

        // 4. 设置默认信用额度和账期（根据客户类型）
        CustomerTypeEnum typeEnum = CustomerTypeEnum.getByCode(dto.getCustomerType());
        if (entity.getCreditLimit() == null) {
            entity.setCreditLimit(typeEnum != null ? typeEnum.getDefaultCreditLimit() : BigDecimal.ZERO);
        }
        if (entity.getPaymentDays() == null) {
            entity.setPaymentDays(typeEnum != null ? typeEnum.getDefaultPaymentDays() : 15);
        }

        // 5. 设置初始值
        entity.setStatus(CustomerStatusEnum.POTENTIAL.getCode());
        entity.setCreditUsed(BigDecimal.ZERO);
        entity.setTotalOrderCount(0);
        entity.setTotalOrderAmount(BigDecimal.ZERO);
        entity.setTotalPaidAmount(BigDecimal.ZERO);
        entity.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        // 6. 保存客户
        customerMapper.insert(entity);

        log.info("创建客户成功: id={}, customerCode={}", entity.getId(), entity.getCustomerCode());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerVO updateCustomer(CustomerUpdateDTO dto) {
        log.info("更新客户: id={}", dto.getId());

        // 1. 校验客户存在
        CustomerEntity entity = customerMapper.selectById(dto.getId());
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        // 2. 校验销售员（若指定）
        if (dto.getSalespersonId() != null) {
            Result<UserDTO> userResult = systemInternalClient.getUserById(dto.getSalespersonId());
            if (userResult == null || !userResult.isSuccess() || userResult.getData() == null) {
                throw new BizException(CrmErrorCode.SALESPERSON_NOT_FOUND, CrmErrorCode.MSG_SALESPERSON_NOT_FOUND);
            }
            if (StrUtil.isBlank(dto.getSalespersonName())) {
                dto.setSalespersonName(userResult.getData().getRealName());
            }
        }

        // 3. 更新字段
        if (dto.getCustomerName() != null) {
            entity.setCustomerName(dto.getCustomerName());
        }
        if (dto.getCustomerType() != null) {
            entity.setCustomerType(dto.getCustomerType());
        }
        if (dto.getSalespersonId() != null) {
            entity.setSalespersonId(dto.getSalespersonId());
            entity.setSalespersonName(dto.getSalespersonName());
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
        if (dto.getAddress() != null) {
            entity.setAddress(dto.getAddress());
        }
        if (dto.getPhone() != null) {
            entity.setPhone(dto.getPhone());
        }
        if (dto.getEmail() != null) {
            entity.setEmail(dto.getEmail());
        }
        if (dto.getFax() != null) {
            entity.setFax(dto.getFax());
        }
        if (dto.getBusinessLicense() != null) {
            entity.setBusinessLicense(dto.getBusinessLicense());
        }
        if (dto.getTaxNumber() != null) {
            entity.setTaxNumber(dto.getTaxNumber());
        }
        if (dto.getBankName() != null) {
            entity.setBankName(dto.getBankName());
        }
        if (dto.getBankAccount() != null) {
            entity.setBankAccount(dto.getBankAccount());
        }
        if (dto.getCreditLimit() != null) {
            entity.setCreditLimit(dto.getCreditLimit());
        }
        if (dto.getPaymentDays() != null) {
            entity.setPaymentDays(dto.getPaymentDays());
        }
        if (dto.getRemark() != null) {
            entity.setRemark(dto.getRemark());
        }

        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        customerMapper.updateById(entity);

        // 清除缓存
        evictCustomerCache(dto.getId());

        log.info("更新客户成功: id={}", dto.getId());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCustomer(Long id) {
        log.info("删除客户: id={}", id);

        // 1. 校验客户存在
        CustomerEntity entity = customerMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        // 2. 仅允许删除潜在客户
        if (entity.getStatus() != CustomerStatusEnum.POTENTIAL.getCode()) {
            throw new BizException(CrmErrorCode.CUSTOMER_STATUS_INVALID, 
                    "仅潜在客户可以删除，当前状态：" + CustomerStatusEnum.getNameByCode(entity.getStatus()));
        }

        // 3. 软删除客户
        entity.setIsDeleted(CrmConstants.IS_DELETED);
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        customerMapper.updateById(entity);

        // 4. 清除缓存
        evictCustomerCache(id);

        log.info("删除客户成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeCustomerStatus(Long id, StatusChangeDTO dto) {
        log.info("变更客户状态: id={}, targetStatus={}", id, dto.getStatus());

        // 1. 校验客户存在
        CustomerEntity entity = customerMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        // 2. 校验状态转换规则
        if (!CustomerStatusEnum.canTransit(entity.getStatus(), dto.getStatus())) {
            throw new BizException(CrmErrorCode.CUSTOMER_STATUS_INVALID,
                    "客户状态不允许变更，当前状态：" + CustomerStatusEnum.getNameByCode(entity.getStatus()) +
                    "，目标状态：" + CustomerStatusEnum.getNameByCode(dto.getStatus()));
        }

        // 3. 更新状态
        entity.setStatus(dto.getStatus());
        if (StrUtil.isNotBlank(dto.getRemark())) {
            entity.setRemark(dto.getRemark());
        }
        entity.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        customerMapper.updateById(entity);

        // 4. 清除缓存
        evictCustomerCache(id);

        log.info("变更客户状态成功: id={}, newStatus={}", id, dto.getStatus());
    }

    @Override
    public List<CustomerOptionVO> getCustomerOptions(CustomerQueryDTO dto) {
        // 构建查询条件
        LambdaQueryWrapper<CustomerEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CustomerEntity::getIsDeleted, CrmConstants.NOT_DELETED);

        // 默认只查询正式客户
        if (dto.getStatus() != null) {
            wrapper.eq(CustomerEntity::getStatus, dto.getStatus());
        } else {
            wrapper.eq(CustomerEntity::getStatus, CustomerStatusEnum.ACTIVE.getCode());
        }

        // 客户名称模糊查询
        if (StrUtil.isNotBlank(dto.getCustomerName())) {
            wrapper.like(CustomerEntity::getCustomerName, dto.getCustomerName());
        }

        // 销售员ID查询
        if (dto.getSalespersonId() != null) {
            wrapper.eq(CustomerEntity::getSalespersonId, dto.getSalespersonId());
        }

        // 限制返回数量
        wrapper.last("LIMIT 50");
        wrapper.orderByDesc(CustomerEntity::getUpdatedAt);

        List<CustomerEntity> entities = customerMapper.selectList(wrapper);

        return entities.stream()
                .map(this::convertToOptionVO)
                .collect(Collectors.toList());
    }

    @Override
    public CreditVO getCustomerCredit(Long id) {
        CustomerEntity entity = customerMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        CreditVO vo = new CreditVO();
        vo.setCustomerId(entity.getId());
        vo.setCustomerName(entity.getCustomerName());
        vo.setCustomerCode(entity.getCustomerCode());
        vo.setCreditLimit(entity.getCreditLimit());
        vo.setCreditUsed(entity.getCreditUsed() != null ? entity.getCreditUsed() : BigDecimal.ZERO);
        vo.setAvailableCredit(entity.getAvailableCredit());
        vo.setPaymentDays(entity.getPaymentDays());

        // 计算信用使用率
        if (entity.getCreditLimit() != null && entity.getCreditLimit().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal usageRate = entity.getCreditUsed()
                    .divide(entity.getCreditLimit(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            vo.setCreditUsageRate(usageRate);
        } else {
            vo.setCreditUsageRate(BigDecimal.ZERO);
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductCredit(Long id, CreditDeductDTO dto) {
        log.info("扣减信用额度: customerId={}, amount={}", id, dto.getAmount());

        // 1. 校验客户存在
        CustomerEntity entity = customerMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        // 2. 校验客户状态（仅正式客户可扣减）
        if (entity.getStatus() != CustomerStatusEnum.ACTIVE.getCode()) {
            throw new BizException(CrmErrorCode.CUSTOMER_STATUS_INVALID, 
                    "仅正式客户可以扣减信用额度，当前状态：" + CustomerStatusEnum.getNameByCode(entity.getStatus()));
        }

        // 3. 校验可用额度
        BigDecimal availableCredit = entity.getAvailableCredit();
        if (availableCredit.compareTo(dto.getAmount()) < 0) {
            throw new BizException(CrmErrorCode.CUSTOMER_CREDIT_INSUFFICIENT,
                    CrmErrorCode.MSG_CUSTOMER_CREDIT_INSUFFICIENT + "，可用额度：" + availableCredit);
        }

        // 4. 扣减额度（使用乐观锁）
        int rows = customerMapper.deductCredit(id, dto.getAmount());
        if (rows == 0) {
            throw new BizException(CrmErrorCode.CUSTOMER_CREDIT_INSUFFICIENT, 
                    "信用额度扣减失败，可能存在并发操作");
        }

        // 5. 清除缓存
        evictCustomerCache(id);

        log.info("扣减信用额度成功: customerId={}, amount={}", id, dto.getAmount());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseCredit(Long id, CreditReleaseDTO dto) {
        log.info("释放信用额度: customerId={}, amount={}", id, dto.getAmount());

        // 1. 校验客户存在
        CustomerEntity entity = customerMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            throw new BizException(CrmErrorCode.CUSTOMER_NOT_FOUND, CrmErrorCode.MSG_CUSTOMER_NOT_FOUND);
        }

        // 2. 释放额度（使用乐观锁）
        int rows = customerMapper.releaseCredit(id, dto.getAmount());
        if (rows == 0) {
            throw new BizException(100001, "信用额度释放失败，可能存在并发操作");
        }

        // 3. 清除缓存
        evictCustomerCache(id);

        log.info("释放信用额度成功: customerId={}, amount={}", id, dto.getAmount());
    }

    @Override
    public CustomerVO getCustomerByIdInternal(Long id) {
        CustomerEntity entity = customerMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == CrmConstants.IS_DELETED) {
            return null;
        }
        return convertToVO(entity);
    }

    @Override
    public List<CustomerVO> batchGetCustomers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<CustomerEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.in(CustomerEntity::getId, ids)
                .eq(CustomerEntity::getIsDeleted, CrmConstants.NOT_DELETED);

        List<CustomerEntity> entities = customerMapper.selectList(wrapper);

        return entities.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 生成客户编码
     * <p>
     * 格式：CUS + yyyyMMdd + 4位序号
     * </p>
     *
     * @return 客户编码
     */
    private String generateCustomerCode() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String key = CUSTOMER_CODE_SEQ_KEY + dateStr;
        
        Long seq = stringRedisTemplate.opsForValue().increment(key);
        if (seq != null && seq == 1) {
            // 设置过期时间为1天
            stringRedisTemplate.expire(key, 1, TimeUnit.DAYS);
        }
        
        return String.format("%s%s%04d", CrmConstants.CUSTOMER_CODE_PREFIX, dateStr, seq);
    }

    /**
     * 清除客户缓存
     *
     * @param customerId 客户ID
     */
    private void evictCustomerCache(Long customerId) {
        String cacheKey = CrmConstants.CACHE_CUSTOMER_PREFIX + customerId;
        stringRedisTemplate.delete(cacheKey);
    }

    /**
     * 转换为客户VO
     *
     * @param entity 客户实体
     * @return 客户VO
     */
    private CustomerVO convertToVO(CustomerEntity entity) {
        CustomerVO vo = new CustomerVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setCustomerTypeName(CustomerTypeEnum.getNameByCode(entity.getCustomerType()));
        vo.setStatusName(CustomerStatusEnum.getNameByCode(entity.getStatus()));
        vo.setAvailableCredit(entity.getAvailableCredit());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    /**
     * 转换为客户选项VO
     *
     * @param entity 客户实体
     * @return 客户选项VO
     */
    private CustomerOptionVO convertToOptionVO(CustomerEntity entity) {
        CustomerOptionVO vo = new CustomerOptionVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setCustomerTypeName(CustomerTypeEnum.getNameByCode(entity.getCustomerType()));
        return vo;
    }

    /**
     * 转换为联系人VO
     *
     * @param entity 联系人实体
     * @return 联系人VO
     */
    private ContactVO convertContactToVO(ContactEntity entity) {
        ContactVO vo = new ContactVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setIsDefaultName(YesNoEnum.getNameByCode(entity.getIsDefault()));
        vo.setIsDecisionMakerName(YesNoEnum.getNameByCode(entity.getIsDecisionMaker()));
        return vo;
    }
}
