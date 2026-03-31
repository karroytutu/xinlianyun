package com.fmc.erp.marketing.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.marketing.dto.PromotionCreateDTO;
import com.fmc.erp.marketing.dto.PromotionUpdateDTO;
import com.fmc.erp.marketing.entity.Promotion;
import com.fmc.erp.marketing.enums.PromotionStatusEnum;
import com.fmc.erp.marketing.enums.PromotionTypeEnum;
import com.fmc.erp.marketing.mapper.PromotionMapper;
import com.fmc.erp.marketing.service.impl.PromotionServiceImpl;
import com.fmc.erp.marketing.vo.PromotionDetailVO;
import com.fmc.erp.marketing.vo.PromotionVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 促销服务测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class PromotionServiceTest {

    @Mock
    private PromotionMapper promotionMapper;

    @InjectMocks
    private PromotionServiceImpl promotionService;

    private PromotionCreateDTO createDTO;
    private Promotion existingPromotion;

    @BeforeEach
    void setUp() {
        createDTO = new PromotionCreateDTO();
        createDTO.setPromotionName("测试促销");
        createDTO.setPromotionType(PromotionTypeEnum.FULL_REDUCTION.getCode());
        createDTO.setStartTime(LocalDateTime.now());
        createDTO.setEndTime(LocalDateTime.now().plusDays(7));

        existingPromotion = new Promotion();
        existingPromotion.setId(1L);
        existingPromotion.setPromotionNo("PROM202401010001");
        existingPromotion.setPromotionName("现有促销");
        existingPromotion.setPromotionType(PromotionTypeEnum.FULL_REDUCTION.getCode());
        existingPromotion.setStatus(PromotionStatusEnum.DRAFT.getCode());
        existingPromotion.setStartTime(LocalDateTime.now());
        existingPromotion.setEndTime(LocalDateTime.now().plusDays(7));
        existingPromotion.setIsDeleted(0);
    }

    @Test
    @DisplayName("测试创建促销方案")
    void testCreatePromotion() {
        when(promotionMapper.insert(any(Promotion.class))).thenAnswer(invocation -> {
            Promotion p = invocation.getArgument(0);
            p.setId(1L);
            return 1;
        });

        PromotionVO result = promotionService.createPromotion(createDTO);

        assertNotNull(result);
        assertNotNull(result.getPromotionNo());
        assertEquals("测试促销", result.getPromotionName());
        assertEquals(PromotionStatusEnum.DRAFT.getCode(), result.getStatus());
        verify(promotionMapper).insert(any(Promotion.class));
    }

    @Test
    @DisplayName("测试查询促销方案详情 - 存在")
    void testGetPromotionByIdExists() {
        when(promotionMapper.selectById(1L)).thenReturn(existingPromotion);

        PromotionDetailVO result = promotionService.getPromotionById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("现有促销", result.getPromotionName());
    }

    @Test
    @DisplayName("测试查询促销方案详情 - 不存在")
    void testGetPromotionByIdNotExists() {
        when(promotionMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            promotionService.getPromotionById(999L);
        });

        assertEquals(600101, exception.getCode());
        assertEquals("促销方案不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试更新促销方案 - 草稿状态成功")
    void testUpdatePromotionDraftSuccess() {
        PromotionUpdateDTO updateDTO = new PromotionUpdateDTO();
        updateDTO.setPromotionName("更新后的促销");

        when(promotionMapper.selectById(1L)).thenReturn(existingPromotion);
        when(promotionMapper.updateById(any(Promotion.class))).thenReturn(1);

        PromotionVO result = promotionService.updatePromotion(1L, updateDTO);

        assertNotNull(result);
        verify(promotionMapper).updateById(any(Promotion.class));
    }

    @Test
    @DisplayName("测试更新促销方案 - 非草稿状态失败")
    void testUpdatePromotionNotDraft() {
        existingPromotion.setStatus(PromotionStatusEnum.ACTIVE.getCode());
        PromotionUpdateDTO updateDTO = new PromotionUpdateDTO();
        updateDTO.setPromotionName("更新后的促销");

        when(promotionMapper.selectById(1L)).thenReturn(existingPromotion);

        BizException exception = assertThrows(BizException.class, () -> {
            promotionService.updatePromotion(1L, updateDTO);
        });

        assertEquals(600102, exception.getCode());
    }

    @Test
    @DisplayName("测试删除促销方案 - 草稿状态成功")
    void testDeletePromotionDraftSuccess() {
        when(promotionMapper.selectById(1L)).thenReturn(existingPromotion);

        assertDoesNotThrow(() -> promotionService.deletePromotion(1L));
        verify(promotionMapper).deleteById(1L);
    }

    @Test
    @DisplayName("测试删除促销方案 - 非草稿状态失败")
    void testDeletePromotionNotDraft() {
        existingPromotion.setStatus(PromotionStatusEnum.ACTIVE.getCode());
        when(promotionMapper.selectById(1L)).thenReturn(existingPromotion);

        BizException exception = assertThrows(BizException.class, () -> {
            promotionService.deletePromotion(1L);
        });

        assertEquals(600102, exception.getCode());
    }

    @Test
    @DisplayName("测试提交审批 - 草稿状态成功")
    void testSubmitForApprovalDraftSuccess() {
        when(promotionMapper.selectById(1L)).thenReturn(existingPromotion);
        when(promotionMapper.updateById(any(Promotion.class))).thenReturn(1);

        assertDoesNotThrow(() -> promotionService.submitForApproval(1L));
        
        verify(promotionMapper).updateById(argThat(p -> 
            PromotionStatusEnum.PENDING.getCode().equals(p.getStatus())
        ));
    }

    @Test
    @DisplayName("测试启用促销方案 - 已审批状态成功")
    void testActivatePromotionApprovedSuccess() {
        existingPromotion.setStatus(PromotionStatusEnum.APPROVED.getCode());
        when(promotionMapper.selectById(1L)).thenReturn(existingPromotion);
        when(promotionMapper.updateById(any(Promotion.class))).thenReturn(1);

        assertDoesNotThrow(() -> promotionService.activatePromotion(1L));
        
        verify(promotionMapper).updateById(argThat(p -> 
            PromotionStatusEnum.ACTIVE.getCode().equals(p.getStatus())
        ));
    }

    @Test
    @DisplayName("测试启用促销方案 - 非已审批状态失败")
    void testActivatePromotionNotApproved() {
        when(promotionMapper.selectById(1L)).thenReturn(existingPromotion);

        BizException exception = assertThrows(BizException.class, () -> {
            promotionService.activatePromotion(1L);
        });

        assertEquals(600102, exception.getCode());
    }

    @Test
    @DisplayName("测试暂停促销方案 - 生效中状态成功")
    void testSuspendPromotionActiveSuccess() {
        existingPromotion.setStatus(PromotionStatusEnum.ACTIVE.getCode());
        when(promotionMapper.selectById(1L)).thenReturn(existingPromotion);
        when(promotionMapper.updateById(any(Promotion.class))).thenReturn(1);

        assertDoesNotThrow(() -> promotionService.suspendPromotion(1L, "测试暂停"));
        
        verify(promotionMapper).updateById(argThat(p -> 
            PromotionStatusEnum.SUSPENDED.getCode().equals(p.getStatus())
        ));
    }

    @Test
    @DisplayName("测试获取生效的促销方案")
    void testGetActivePromotions() {
        when(promotionMapper.selectActivePromotions(any(), any(), any()))
                .thenReturn(Collections.singletonList(existingPromotion));

        var result = promotionService.getActivePromotions(1L, 1L, Collections.singletonList(1L));

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }
}
