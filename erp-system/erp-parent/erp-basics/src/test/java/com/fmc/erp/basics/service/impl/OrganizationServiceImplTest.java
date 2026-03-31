package com.fmc.erp.basics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.basics.constant.BasicsErrorCode;
import com.fmc.erp.basics.dto.OrganizationCreateDTO;
import com.fmc.erp.basics.dto.OrganizationUpdateDTO;
import com.fmc.erp.basics.entity.OrganizationEntity;
import com.fmc.erp.basics.mapper.OrganizationMapper;
import com.fmc.erp.basics.vo.OrganizationTreeVO;
import com.fmc.erp.basics.vo.OrganizationVO;
import com.fmc.erp.common.exception.BizException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 组织机构服务单元测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class OrganizationServiceImplTest {

    @Mock
    private OrganizationMapper organizationMapper;

    @InjectMocks
    private OrganizationServiceImpl organizationService;

    @Test
    @DisplayName("shouldCreateOrganizationSuccessfully - 正常创建根组织（无parentId）")
    void shouldCreateOrganizationSuccessfully() {
        // given
        OrganizationCreateDTO dto = new OrganizationCreateDTO();
        dto.setOrgCode("ORG001");
        dto.setOrgName("总公司");
        dto.setOrgType(1);
        dto.setParentId(null);
        dto.setLeaderName("张三");
        dto.setPhone("13800138000");

        // 模拟编码不存在
        when(organizationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        // 模拟插入成功
        when(organizationMapper.insert(any(OrganizationEntity.class))).thenAnswer(invocation -> {
            OrganizationEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return 1;
        });

        // when
        OrganizationVO result = organizationService.createOrganization(dto);

        // then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("ORG001", result.getOrgCode());
        assertEquals("总公司", result.getOrgName());
        assertEquals("/", result.getParentPath());
        assertEquals(1, result.getLevel());
        assertEquals(1, result.getStatus());
        verify(organizationMapper).selectCount(any(LambdaQueryWrapper.class));
        verify(organizationMapper).insert(any(OrganizationEntity.class));
    }

    @Test
    @DisplayName("shouldCreateChildOrganization - 创建子组织时正确计算 level、parentPath")
    void shouldCreateChildOrganization() {
        // given
        OrganizationCreateDTO dto = new OrganizationCreateDTO();
        dto.setOrgCode("ORG002");
        dto.setOrgName("销售部");
        dto.setOrgType(2);
        dto.setParentId(1L);

        // 父组织实体
        OrganizationEntity parentEntity = new OrganizationEntity();
        parentEntity.setId(1L);
        parentEntity.setOrgCode("ORG001");
        parentEntity.setOrgName("总公司");
        parentEntity.setParentPath("/");
        parentEntity.setLevel(1);

        // 模拟编码不存在
        when(organizationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        // 模拟父组织存在
        when(organizationMapper.selectById(1L)).thenReturn(parentEntity);
        // 模拟插入成功
        when(organizationMapper.insert(any(OrganizationEntity.class))).thenAnswer(invocation -> {
            OrganizationEntity entity = invocation.getArgument(0);
            entity.setId(2L);
            return 1;
        });

        // when
        OrganizationVO result = organizationService.createOrganization(dto);

        // then
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("ORG002", result.getOrgCode());
        assertEquals("/1/", result.getParentPath());
        assertEquals(2, result.getLevel());
        verify(organizationMapper).selectById(1L);
        verify(organizationMapper).insert(any(OrganizationEntity.class));
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenOrgCodeDuplicate - 编码重复时抛 BizException")
    void shouldThrowExceptionWhenOrgCodeDuplicate() {
        // given
        OrganizationCreateDTO dto = new OrganizationCreateDTO();
        dto.setOrgCode("ORG001");
        dto.setOrgName("总公司");

        // 模拟编码已存在
        when(organizationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> organizationService.createOrganization(dto));
        assertEquals(BasicsErrorCode.ORG_CODE_EXISTS, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_ORG_CODE_EXISTS, exception.getMessage());
        verify(organizationMapper).selectCount(any(LambdaQueryWrapper.class));
        verify(organizationMapper, never()).insert(any());
    }

    @Test
    @DisplayName("shouldDeleteOrganizationSuccessfully - 正常删除")
    void shouldDeleteOrganizationSuccessfully() {
        // given
        Long orgId = 1L;
        OrganizationEntity entity = new OrganizationEntity();
        entity.setId(orgId);
        entity.setOrgCode("ORG001");
        entity.setOrgName("总公司");

        when(organizationMapper.selectById(orgId)).thenReturn(entity);
        when(organizationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(organizationMapper.deleteById(orgId)).thenReturn(1);

        // when
        organizationService.deleteOrganization(orgId);

        // then
        verify(organizationMapper).selectById(orgId);
        verify(organizationMapper).selectCount(any(LambdaQueryWrapper.class));
        verify(organizationMapper).deleteById(orgId);
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenDeleteOrgWithChildren - 有子组织时抛异常不允许删除")
    void shouldThrowExceptionWhenDeleteOrgWithChildren() {
        // given
        Long orgId = 1L;
        OrganizationEntity entity = new OrganizationEntity();
        entity.setId(orgId);
        entity.setOrgCode("ORG001");
        entity.setOrgName("总公司");

        when(organizationMapper.selectById(orgId)).thenReturn(entity);
        // 模拟存在子组织
        when(organizationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(2L);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> organizationService.deleteOrganization(orgId));
        assertEquals(BasicsErrorCode.ORG_HAS_CHILDREN, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_ORG_HAS_CHILDREN, exception.getMessage());
        verify(organizationMapper, never()).deleteById(any());
    }

    @Test
    @DisplayName("shouldBuildOrganizationTreeCorrectly - 树形结构构建正确")
    void shouldBuildOrganizationTreeCorrectly() {
        // given
        OrganizationEntity root = new OrganizationEntity();
        root.setId(1L);
        root.setOrgCode("ORG001");
        root.setOrgName("总公司");
        root.setParentId(null);
        root.setParentPath("/");
        root.setLevel(1);
        root.setSortOrder(1);

        OrganizationEntity child1 = new OrganizationEntity();
        child1.setId(2L);
        child1.setOrgCode("ORG002");
        child1.setOrgName("销售部");
        child1.setParentId(1L);
        child1.setParentPath("/1/");
        child1.setLevel(2);
        child1.setSortOrder(1);

        OrganizationEntity child2 = new OrganizationEntity();
        child2.setId(3L);
        child2.setOrgCode("ORG003");
        child2.setOrgName("技术部");
        child2.setParentId(1L);
        child2.setParentPath("/1/");
        child2.setLevel(2);
        child2.setSortOrder(2);

        OrganizationEntity grandChild = new OrganizationEntity();
        grandChild.setId(4L);
        grandChild.setOrgCode("ORG004");
        grandChild.setOrgName("前端组");
        grandChild.setParentId(3L);
        grandChild.setParentPath("/1/3/");
        grandChild.setLevel(3);
        grandChild.setSortOrder(1);

        List<OrganizationEntity> allOrgs = Arrays.asList(root, child1, child2, grandChild);
        when(organizationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(allOrgs);

        // when
        List<OrganizationTreeVO> result = organizationService.getOrganizationTree();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("总公司", result.get(0).getOrgName());
        assertEquals(2, result.get(0).getChildren().size());
        
        // 验证技术部下有前端组
        OrganizationTreeVO techDept = result.get(0).getChildren().stream()
                .filter(vo -> "技术部".equals(vo.getOrgName()))
                .findFirst()
                .orElse(null);
        assertNotNull(techDept);
        assertEquals(1, techDept.getChildren().size());
        assertEquals("前端组", techDept.getChildren().get(0).getOrgName());
    }

    @Test
    @DisplayName("shouldReturnEmptyTreeWhenNoOrganizations - 无组织时返回空列表")
    void shouldReturnEmptyTreeWhenNoOrganizations() {
        // given
        when(organizationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        // when
        List<OrganizationTreeVO> result = organizationService.getOrganizationTree();

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("shouldGetOrganizationByIdSuccessfully - 根据ID获取组织成功")
    void shouldGetOrganizationByIdSuccessfully() {
        // given
        Long orgId = 1L;
        OrganizationEntity entity = new OrganizationEntity();
        entity.setId(orgId);
        entity.setOrgCode("ORG001");
        entity.setOrgName("总公司");
        entity.setOrgType(1);
        entity.setStatus(1);

        when(organizationMapper.selectById(orgId)).thenReturn(entity);

        // when
        OrganizationVO result = organizationService.getOrganizationById(orgId);

        // then
        assertNotNull(result);
        assertEquals(orgId, result.getId());
        assertEquals("ORG001", result.getOrgCode());
        assertEquals("总公司", result.getOrgName());
    }

    @Test
    @DisplayName("shouldThrowExceptionWhenOrganizationNotFound - 组织不存在时抛异常")
    void shouldThrowExceptionWhenOrganizationNotFound() {
        // given
        Long orgId = 999L;
        when(organizationMapper.selectById(orgId)).thenReturn(null);

        // when & then
        BizException exception = assertThrows(BizException.class,
                () -> organizationService.getOrganizationById(orgId));
        assertEquals(BasicsErrorCode.ORG_NOT_FOUND, exception.getCode());
        assertEquals(BasicsErrorCode.MSG_ORG_NOT_FOUND, exception.getMessage());
    }

    @Test
    @DisplayName("shouldUpdateOrganizationSuccessfully - 正常更新组织")
    void shouldUpdateOrganizationSuccessfully() {
        // given
        OrganizationUpdateDTO dto = new OrganizationUpdateDTO();
        dto.setId(1L);
        dto.setOrgName("新总公司名称");
        dto.setLeaderName("李四");
        dto.setPhone("13900139000");

        OrganizationEntity existingEntity = new OrganizationEntity();
        existingEntity.setId(1L);
        existingEntity.setOrgCode("ORG001");
        existingEntity.setOrgName("总公司");
        existingEntity.setOrgType(1);

        when(organizationMapper.selectById(1L)).thenReturn(existingEntity);
        when(organizationMapper.updateById(any(OrganizationEntity.class))).thenReturn(1);

        // when
        OrganizationVO result = organizationService.updateOrganization(dto);

        // then
        assertNotNull(result);
        assertEquals("新总公司名称", result.getOrgName());
        assertEquals("李四", result.getLeaderName());
        assertEquals("13900139000", result.getPhone());
        verify(organizationMapper).updateById(any(OrganizationEntity.class));
    }

    @Test
    @DisplayName("shouldToggleStatusSuccessfully - 切换状态成功")
    void shouldToggleStatusSuccessfully() {
        // given
        Long orgId = 1L;
        Integer newStatus = 0;

        OrganizationEntity entity = new OrganizationEntity();
        entity.setId(orgId);
        entity.setOrgCode("ORG001");
        entity.setOrgName("总公司");
        entity.setStatus(1);

        when(organizationMapper.selectById(orgId)).thenReturn(entity);
        when(organizationMapper.updateById(any(OrganizationEntity.class))).thenReturn(1);

        // when
        organizationService.toggleStatus(orgId, newStatus);

        // then
        assertEquals(newStatus, entity.getStatus());
        verify(organizationMapper).updateById(entity);
    }
}
