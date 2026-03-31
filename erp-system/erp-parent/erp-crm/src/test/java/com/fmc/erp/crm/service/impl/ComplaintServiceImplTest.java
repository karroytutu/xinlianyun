package com.fmc.erp.crm.service.impl;

import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.crm.constant.CrmConstants;
import com.fmc.erp.crm.constant.CrmErrorCode;
import com.fmc.erp.crm.dto.ComplaintCreateDTO;
import com.fmc.erp.crm.dto.ComplaintHandleDTO;
import com.fmc.erp.crm.dto.StatusChangeDTO;
import com.fmc.erp.crm.entity.ComplaintEntity;
import com.fmc.erp.crm.entity.CustomerEntity;
import com.fmc.erp.crm.enums.ComplaintStatusEnum;
import com.fmc.erp.crm.enums.ComplaintTypeEnum;
import com.fmc.erp.crm.mapper.ComplaintMapper;
import com.fmc.erp.crm.mapper.CustomerMapper;
import com.fmc.erp.crm.vo.ComplaintVO;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 投诉建议服务实现类单元测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("投诉建议服务测试")
class ComplaintServiceImplTest {

    @Mock
    private ComplaintMapper complaintMapper;

    @Mock
    private CustomerMapper customerMapper;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private ComplaintServiceImpl complaintService;

    private ComplaintEntity testComplaint;
    private CustomerEntity testCustomer;
    private ComplaintCreateDTO createDTO;
    private ComplaintHandleDTO handleDTO;
    private StatusChangeDTO statusChangeDTO;

    @BeforeEach
    void setUp() {
        // 准备测试客户
        testCustomer = new CustomerEntity();
        testCustomer.setId(1L);
        testCustomer.setCustomerCode("CUS202503310001");
        testCustomer.setCustomerName("测试客户");
        testCustomer.setIsDeleted(CrmConstants.NOT_DELETED);

        // 准备测试投诉
        testComplaint = new ComplaintEntity();
        testComplaint.setId(1L);
        testComplaint.setComplaintNo("CP202503310001");
        testComplaint.setCustomerId(1L);
        testComplaint.setCustomerName("测试客户");
        testComplaint.setComplaintType(ComplaintTypeEnum.COMPLAINT.getCode());
        testComplaint.setTitle("产品质量问题");
        testComplaint.setContent("产品出现破损");
        testComplaint.setStatus(ComplaintStatusEnum.PENDING.getCode());
        testComplaint.setIsDeleted(CrmConstants.NOT_DELETED);

        // 准备创建投诉DTO
        createDTO = new ComplaintCreateDTO();
        createDTO.setCustomerId(1L);
        createDTO.setComplaintType(ComplaintTypeEnum.COMPLAINT.getCode());
        createDTO.setTitle("新投诉");
        createDTO.setContent("投诉内容描述");

        // 准备处理投诉DTO
        handleDTO = new ComplaintHandleDTO();
        handleDTO.setHandlerId(10L);
        handleDTO.setHandlerName("处理人");
        handleDTO.setHandleResult("已处理完成");

        // 准备状态变更DTO
        statusChangeDTO = new StatusChangeDTO();
        statusChangeDTO.setStatus(ComplaintStatusEnum.PROCESSING.getCode());
    }

    @Test
    @DisplayName("创建投诉成功 - 正常创建")
    void shouldCreateComplaintSuccessfully() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            when(customerMapper.selectById(1L)).thenReturn(testCustomer);
            when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.increment(anyString())).thenReturn(1L);
            when(stringRedisTemplate.expire(anyString(), anyLong(), any())).thenReturn(true);
            when(complaintMapper.insert(any(ComplaintEntity.class))).thenAnswer(invocation -> {
                ComplaintEntity entity = invocation.getArgument(0);
                entity.setId(100L);
                return 1;
            });

            // When
            ComplaintVO result = complaintService.createComplaint(createDTO);

            // Then
            assertNotNull(result);
            verify(customerMapper).selectById(1L);
            verify(complaintMapper).insert(any(ComplaintEntity.class));
        }
    }

    @Test
    @DisplayName("创建投诉失败 - 客户不存在")
    void shouldThrowWhenCustomerNotFoundForCreateComplaint() {
        // Given
        when(customerMapper.selectById(999L)).thenReturn(null);
        createDTO.setCustomerId(999L);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> complaintService.createComplaint(createDTO));
        assertEquals(CrmErrorCode.CUSTOMER_NOT_FOUND, exception.getCode());

        verify(complaintMapper, never()).insert(any(ComplaintEntity.class));
    }

    @Test
    @DisplayName("处理投诉成功 - 正常处理")
    void shouldHandleComplaintSuccessfully() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            testComplaint.setStatus(ComplaintStatusEnum.PENDING.getCode());
            
            when(complaintMapper.selectById(1L)).thenReturn(testComplaint);
            when(complaintMapper.updateById(any(ComplaintEntity.class))).thenReturn(1);

            // When
            assertDoesNotThrow(() -> complaintService.handleComplaint(1L, handleDTO));

            // Then
            verify(complaintMapper).selectById(1L);
            verify(complaintMapper).updateById(argThat(entity -> 
                    entity.getStatus().equals(ComplaintStatusEnum.HANDLED.getCode()) &&
                    entity.getHandlerId().equals(10L) &&
                    "已处理完成".equals(entity.getHandleResult())));
        }
    }

    @Test
    @DisplayName("处理投诉失败 - 投诉已处理不可再次处理")
    void shouldThrowWhenComplaintAlreadyHandled() {
        // Given
        testComplaint.setStatus(ComplaintStatusEnum.HANDLED.getCode());
        when(complaintMapper.selectById(1L)).thenReturn(testComplaint);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> complaintService.handleComplaint(1L, handleDTO));
        assertEquals(CrmErrorCode.COMPLAINT_STATUS_INVALID, exception.getCode());

        verify(complaintMapper, never()).updateById(any(ComplaintEntity.class));
    }

    @Test
    @DisplayName("变更投诉状态成功 - 合法状态转换（待处理->处理中）")
    void shouldChangeComplaintStatusSuccessfully() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            testComplaint.setStatus(ComplaintStatusEnum.PENDING.getCode());
            statusChangeDTO.setStatus(ComplaintStatusEnum.PROCESSING.getCode());
            
            when(complaintMapper.selectById(1L)).thenReturn(testComplaint);
            when(complaintMapper.updateById(any(ComplaintEntity.class))).thenReturn(1);

            // When
            assertDoesNotThrow(() -> complaintService.changeComplaintStatus(1L, statusChangeDTO));

            // Then
            verify(complaintMapper).selectById(1L);
            verify(complaintMapper).updateById(argThat(entity -> 
                    entity.getStatus().equals(ComplaintStatusEnum.PROCESSING.getCode())));
        }
    }

    @Test
    @DisplayName("变更投诉状态失败 - 非法状态转换（待处理->已处理）")
    void shouldThrowWhenInvalidComplaintStatusTransition() {
        // Given
        // 待处理不能直接跳到已处理（必须经过处理中）
        testComplaint.setStatus(ComplaintStatusEnum.PENDING.getCode());
        statusChangeDTO.setStatus(ComplaintStatusEnum.HANDLED.getCode());
        
        when(complaintMapper.selectById(1L)).thenReturn(testComplaint);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> complaintService.changeComplaintStatus(1L, statusChangeDTO));
        assertEquals(CrmErrorCode.COMPLAINT_STATUS_INVALID, exception.getCode());

        verify(complaintMapper, never()).updateById(any(ComplaintEntity.class));
    }

    @Test
    @DisplayName("满意度评价成功 - 已处理状态可评价")
    void shouldEvaluateSatisfactionSuccessfully() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            testComplaint.setStatus(ComplaintStatusEnum.HANDLED.getCode());
            
            when(complaintMapper.selectById(1L)).thenReturn(testComplaint);
            when(complaintMapper.updateById(any(ComplaintEntity.class))).thenReturn(1);

            // When
            assertDoesNotThrow(() -> complaintService.evaluateSatisfaction(1L, 5, "非常满意"));

            // Then
            verify(complaintMapper).selectById(1L);
            verify(complaintMapper).updateById(argThat(entity -> 
                    entity.getSatisfaction().equals(5) &&
                    "非常满意".equals(entity.getFeedback())));
        }
    }

    @Test
    @DisplayName("满意度评价失败 - 未处理状态不可评价")
    void shouldThrowWhenEvaluateNotHandledComplaint() {
        // Given
        testComplaint.setStatus(ComplaintStatusEnum.PENDING.getCode());
        when(complaintMapper.selectById(1L)).thenReturn(testComplaint);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> complaintService.evaluateSatisfaction(1L, 5, "非常满意"));
        assertEquals(CrmErrorCode.COMPLAINT_STATUS_INVALID, exception.getCode());

        verify(complaintMapper, never()).updateById(any(ComplaintEntity.class));
    }

    @Test
    @DisplayName("满意度评价失败 - 处理中状态不可评价")
    void shouldThrowWhenEvaluateProcessingComplaint() {
        // Given
        testComplaint.setStatus(ComplaintStatusEnum.PROCESSING.getCode());
        when(complaintMapper.selectById(1L)).thenReturn(testComplaint);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> complaintService.evaluateSatisfaction(1L, 4, "满意"));
        assertEquals(CrmErrorCode.COMPLAINT_STATUS_INVALID, exception.getCode());

        verify(complaintMapper, never()).updateById(any(ComplaintEntity.class));
    }

    @Test
    @DisplayName("处理投诉成功 - 处理中状态可继续处理")
    void shouldHandleProcessingComplaint() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            testComplaint.setStatus(ComplaintStatusEnum.PROCESSING.getCode());
            
            when(complaintMapper.selectById(1L)).thenReturn(testComplaint);
            when(complaintMapper.updateById(any(ComplaintEntity.class))).thenReturn(1);

            // When
            assertDoesNotThrow(() -> complaintService.handleComplaint(1L, handleDTO));

            // Then
            verify(complaintMapper).updateById(argThat(entity -> 
                    entity.getStatus().equals(ComplaintStatusEnum.HANDLED.getCode())));
        }
    }

    @Test
    @DisplayName("变更投诉状态失败 - 投诉不存在")
    void shouldThrowWhenComplaintNotFoundForStatusChange() {
        // Given
        when(complaintMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> complaintService.changeComplaintStatus(999L, statusChangeDTO));
        assertEquals(CrmErrorCode.COMPLAINT_NOT_FOUND, exception.getCode());

        verify(complaintMapper, never()).updateById(any(ComplaintEntity.class));
    }

    @Test
    @DisplayName("满意度评价失败 - 投诉不存在")
    void shouldThrowWhenComplaintNotFoundForEvaluation() {
        // Given
        when(complaintMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, 
                () -> complaintService.evaluateSatisfaction(999L, 5, "非常满意"));
        assertEquals(CrmErrorCode.COMPLAINT_NOT_FOUND, exception.getCode());

        verify(complaintMapper, never()).updateById(any(ComplaintEntity.class));
    }
}
