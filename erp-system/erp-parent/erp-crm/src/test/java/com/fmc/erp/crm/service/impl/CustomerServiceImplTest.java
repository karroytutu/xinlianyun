package com.fmc.erp.crm.service.impl;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.system.UserDTO;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.crm.client.SystemInternalClient;
import com.fmc.erp.crm.constant.CrmConstants;
import com.fmc.erp.crm.constant.CrmErrorCode;
import com.fmc.erp.crm.dto.CreditDeductDTO;
import com.fmc.erp.crm.dto.CustomerCreateDTO;
import com.fmc.erp.crm.dto.StatusChangeDTO;
import com.fmc.erp.crm.entity.CustomerEntity;
import com.fmc.erp.crm.enums.CustomerStatusEnum;
import com.fmc.erp.crm.enums.CustomerTypeEnum;
import com.fmc.erp.crm.mapper.ContactMapper;
import com.fmc.erp.crm.mapper.CustomerMapper;
import com.fmc.erp.crm.vo.CustomerVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 客户服务实现类单元测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("客户服务测试")
class CustomerServiceImplTest {

    @Mock
    private CustomerMapper customerMapper;

    @Mock
    private ContactMapper contactMapper;

    @Mock
    private SystemInternalClient systemInternalClient;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private CustomerEntity testCustomer;
    private CustomerCreateDTO createDTO;
    private StatusChangeDTO statusChangeDTO;
    private CreditDeductDTO creditDeductDTO;

    @BeforeEach
    void setUp() {
        // 准备测试客户
        testCustomer = new CustomerEntity();
        testCustomer.setId(1L);
        testCustomer.setCustomerCode("CUS202503310001");
        testCustomer.setCustomerName("测试客户");
        testCustomer.setCustomerType(CustomerTypeEnum.SUPERMARKET.getCode());
        testCustomer.setStatus(CustomerStatusEnum.ACTIVE.getCode());
        testCustomer.setCreditLimit(new BigDecimal("100000.00"));
        testCustomer.setCreditUsed(new BigDecimal("30000.00"));
        testCustomer.setPaymentDays(30);
        testCustomer.setIsDeleted(CrmConstants.NOT_DELETED);

        // 准备创建客户DTO
        createDTO = new CustomerCreateDTO();
        createDTO.setCustomerName("新客户");
        createDTO.setCustomerType(CustomerTypeEnum.SUPERMARKET.getCode());
        createDTO.setProvince("广东省");
        createDTO.setCity("深圳市");

        // 准备状态变更DTO
        statusChangeDTO = new StatusChangeDTO();
        statusChangeDTO.setStatus(CustomerStatusEnum.ACTIVE.getCode());

        // 准备信用扣减DTO
        creditDeductDTO = new CreditDeductDTO();
        creditDeductDTO.setCustomerId(1L);
        creditDeductDTO.setAmount(new BigDecimal("10000.00"));
    }

    @Test
    @DisplayName("创建客户成功 - 自动生成编码")
    void shouldCreateCustomerSuccessfully() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.increment(anyString())).thenReturn(1L);
            when(stringRedisTemplate.expire(anyString(), anyLong(), any())).thenReturn(true);
            when(customerMapper.insert(any(CustomerEntity.class))).thenAnswer(invocation -> {
                CustomerEntity entity = invocation.getArgument(0);
                entity.setId(100L);
                return 1;
            });

            // When
            CustomerVO result = customerService.createCustomer(createDTO);

            // Then
            assertNotNull(result);
            verify(customerMapper).insert(any(CustomerEntity.class));
        }
    }

    @Test
    @DisplayName("创建客户失败 - 编码重复抛异常")
    void shouldThrowWhenCustomerCodeExists() {
        // Given
        createDTO.setCustomerCode("CUS202503310001");
        when(customerMapper.existsByCode("CUS202503310001")).thenReturn(true);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> customerService.createCustomer(createDTO));
        assertEquals(CrmErrorCode.CUSTOMER_CODE_EXISTS, exception.getCode());

        verify(customerMapper, never()).insert(any(CustomerEntity.class));
    }

    @Test
    @DisplayName("变更客户状态成功 - 合法状态转换（潜在->正式）")
    void shouldChangeCustomerStatusSuccessfully() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            
            // 设置为潜在客户状态
            testCustomer.setStatus(CustomerStatusEnum.POTENTIAL.getCode());
            statusChangeDTO.setStatus(CustomerStatusEnum.ACTIVE.getCode());
            
            when(customerMapper.selectById(1L)).thenReturn(testCustomer);
            when(customerMapper.updateById(any(CustomerEntity.class))).thenReturn(1);
            when(stringRedisTemplate.delete(anyString())).thenReturn(true);

            // When
            assertDoesNotThrow(() -> customerService.changeCustomerStatus(1L, statusChangeDTO));

            // Then
            verify(customerMapper).selectById(1L);
            verify(customerMapper).updateById(argThat(entity -> 
                    entity.getStatus().equals(CustomerStatusEnum.ACTIVE.getCode())));
        }
    }

    @Test
    @DisplayName("变更客户状态失败 - 非法状态转换抛异常（潜在->停用）")
    void shouldThrowWhenInvalidStatusTransition() {
        // Given
        // 潜在客户不能直接变为停用
        testCustomer.setStatus(CustomerStatusEnum.POTENTIAL.getCode());
        statusChangeDTO.setStatus(CustomerStatusEnum.DISABLED.getCode());
        
        when(customerMapper.selectById(1L)).thenReturn(testCustomer);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> customerService.changeCustomerStatus(1L, statusChangeDTO));
        assertEquals(CrmErrorCode.CUSTOMER_STATUS_INVALID, exception.getCode());

        verify(customerMapper, never()).updateById(any(CustomerEntity.class));
    }

    @Test
    @DisplayName("扣减信用额度成功 - 额度充足")
    void shouldDeductCreditSuccessfully() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            
            // 可用额度 = 100000 - 30000 = 70000，扣减10000
            testCustomer.setStatus(CustomerStatusEnum.ACTIVE.getCode());
            creditDeductDTO.setAmount(new BigDecimal("10000.00"));
            
            when(customerMapper.selectById(1L)).thenReturn(testCustomer);
            when(customerMapper.deductCredit(eq(1L), any(BigDecimal.class))).thenReturn(1);
            when(stringRedisTemplate.delete(anyString())).thenReturn(true);

            // When
            assertDoesNotThrow(() -> customerService.deductCredit(1L, creditDeductDTO));

            // Then
            verify(customerMapper).selectById(1L);
            verify(customerMapper).deductCredit(eq(1L), eq(new BigDecimal("10000.00")));
        }
    }

    @Test
    @DisplayName("扣减信用额度失败 - 额度不足抛异常")
    void shouldThrowWhenCreditInsufficient() {
        // Given
        // 可用额度 = 100000 - 30000 = 70000，扣减80000
        testCustomer.setStatus(CustomerStatusEnum.ACTIVE.getCode());
        creditDeductDTO.setAmount(new BigDecimal("80000.00"));
        
        when(customerMapper.selectById(1L)).thenReturn(testCustomer);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> customerService.deductCredit(1L, creditDeductDTO));
        assertEquals(CrmErrorCode.CUSTOMER_CREDIT_INSUFFICIENT, exception.getCode());

        verify(customerMapper, never()).deductCredit(anyLong(), any(BigDecimal.class));
    }

    @Test
    @DisplayName("扣减信用额度失败 - 非正式客户不可扣减")
    void shouldThrowWhenCustomerNotActive() {
        // Given
        testCustomer.setStatus(CustomerStatusEnum.POTENTIAL.getCode());
        creditDeductDTO.setAmount(new BigDecimal("10000.00"));
        
        when(customerMapper.selectById(1L)).thenReturn(testCustomer);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> customerService.deductCredit(1L, creditDeductDTO));
        assertEquals(CrmErrorCode.CUSTOMER_STATUS_INVALID, exception.getCode());

        verify(customerMapper, never()).deductCredit(anyLong(), any(BigDecimal.class));
    }

    @Test
    @DisplayName("扣减信用额度失败 - 客户不存在")
    void shouldThrowWhenCustomerNotFoundForDeductCredit() {
        // Given
        when(customerMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> customerService.deductCredit(999L, creditDeductDTO));
        assertEquals(CrmErrorCode.CUSTOMER_NOT_FOUND, exception.getCode());

        verify(customerMapper, never()).deductCredit(anyLong(), any(BigDecimal.class));
    }

    @Test
    @DisplayName("变更客户状态失败 - 客户不存在")
    void shouldThrowWhenCustomerNotFoundForStatusChange() {
        // Given
        when(customerMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> customerService.changeCustomerStatus(999L, statusChangeDTO));
        assertEquals(CrmErrorCode.CUSTOMER_NOT_FOUND, exception.getCode());

        verify(customerMapper, never()).updateById(any(CustomerEntity.class));
    }

    @Test
    @DisplayName("变更客户状态成功 - 正式客户变为停用")
    void shouldChangeActiveToDisabled() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            
            testCustomer.setStatus(CustomerStatusEnum.ACTIVE.getCode());
            statusChangeDTO.setStatus(CustomerStatusEnum.DISABLED.getCode());
            
            when(customerMapper.selectById(1L)).thenReturn(testCustomer);
            when(customerMapper.updateById(any(CustomerEntity.class))).thenReturn(1);
            when(stringRedisTemplate.delete(anyString())).thenReturn(true);

            // When
            assertDoesNotThrow(() -> customerService.changeCustomerStatus(1L, statusChangeDTO));

            // Then
            verify(customerMapper).updateById(argThat(entity -> 
                    entity.getStatus().equals(CustomerStatusEnum.DISABLED.getCode())));
        }
    }
}
