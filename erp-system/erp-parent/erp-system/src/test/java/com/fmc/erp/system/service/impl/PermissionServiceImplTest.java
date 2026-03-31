package com.fmc.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.system.constant.SystemErrorCode;
import com.fmc.erp.system.entity.PermissionEntity;
import com.fmc.erp.system.mapper.PermissionMapper;
import com.fmc.erp.system.mapper.UserMapper;
import com.fmc.erp.system.vo.PermissionTreeVO;
import org.junit.jupiter.api.BeforeEach;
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
 * 权限服务实现类单元测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("权限服务测试")
class PermissionServiceImplTest {

    @Mock
    private PermissionMapper permissionMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private PermissionServiceImpl permissionService;

    private PermissionEntity rootPermission;
    private PermissionEntity childPermission1;
    private PermissionEntity childPermission2;
    private PermissionEntity grandChildPermission;

    @BeforeEach
    void setUp() {
        // 准备根权限
        rootPermission = new PermissionEntity();
        rootPermission.setId(1L);
        rootPermission.setPermissionCode("system");
        rootPermission.setPermissionName("系统管理");
        rootPermission.setPermissionType(1);
        rootPermission.setParentId(0L);
        rootPermission.setSortOrder(1);
        rootPermission.setStatus(1);
        rootPermission.setIsDeleted(0);

        // 准备子权限1
        childPermission1 = new PermissionEntity();
        childPermission1.setId(2L);
        childPermission1.setPermissionCode("system:user");
        childPermission1.setPermissionName("用户管理");
        childPermission1.setPermissionType(1);
        childPermission1.setParentId(1L);
        childPermission1.setSortOrder(1);
        childPermission1.setStatus(1);
        childPermission1.setIsDeleted(0);

        // 准备子权限2
        childPermission2 = new PermissionEntity();
        childPermission2.setId(3L);
        childPermission2.setPermissionCode("system:role");
        childPermission2.setPermissionName("角色管理");
        childPermission2.setPermissionType(1);
        childPermission2.setParentId(1L);
        childPermission2.setSortOrder(2);
        childPermission2.setStatus(1);
        childPermission2.setIsDeleted(0);

        // 准备孙权限
        grandChildPermission = new PermissionEntity();
        grandChildPermission.setId(4L);
        grandChildPermission.setPermissionCode("system:user:add");
        grandChildPermission.setPermissionName("新增用户");
        grandChildPermission.setPermissionType(2);
        grandChildPermission.setParentId(2L);
        grandChildPermission.setSortOrder(1);
        grandChildPermission.setStatus(1);
        grandChildPermission.setIsDeleted(0);
    }

    @Test
    @DisplayName("构建权限树 - 正常构建多级权限")
    void shouldBuildPermissionTree() {
        // Given
        List<PermissionEntity> allPermissions = Arrays.asList(
                rootPermission, childPermission1, childPermission2, grandChildPermission
        );
        when(permissionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(allPermissions);

        // When
        List<PermissionTreeVO> result = permissionService.getPermissionTree();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size()); // 只有一个根节点

        PermissionTreeVO rootNode = result.get(0);
        assertEquals("system", rootNode.getPermissionCode());
        assertEquals("系统管理", rootNode.getPermissionName());

        // 检查子节点
        assertNotNull(rootNode.getChildren());
        assertEquals(2, rootNode.getChildren().size());

        // 检查第一个子节点（用户管理）
        PermissionTreeVO userNode = rootNode.getChildren().stream()
                .filter(p -> "system:user".equals(p.getPermissionCode()))
                .findFirst()
                .orElse(null);
        assertNotNull(userNode);
        assertEquals("用户管理", userNode.getPermissionName());

        // 检查孙节点
        assertNotNull(userNode.getChildren());
        assertEquals(1, userNode.getChildren().size());
        assertEquals("system:user:add", userNode.getChildren().get(0).getPermissionCode());
    }

    @Test
    @DisplayName("构建权限树 - 空权限列表返回空树")
    void shouldReturnEmptyTreeWhenNoPermissions() {
        // Given
        when(permissionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        // When
        List<PermissionTreeVO> result = permissionService.getPermissionTree();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("权限校验 - 用户有此权限")
    void shouldCheckPermissionWhenUserHasPermission() {
        // Given
        List<String> userPermissions = Arrays.asList("system", "system:user", "system:user:add");
        when(userMapper.selectPermissionsByUserId(1L)).thenReturn(userPermissions);

        // When
        boolean result = permissionService.checkPermission(1L, "system:user:add");

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("权限校验 - 用户没有此权限")
    void shouldCheckPermissionWhenUserLacksPermission() {
        // Given
        List<String> userPermissions = Arrays.asList("system", "system:user");
        when(userMapper.selectPermissionsByUserId(1L)).thenReturn(userPermissions);

        // When
        boolean result = permissionService.checkPermission(1L, "system:user:delete");

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("权限校验 - 用户无任何权限")
    void shouldCheckPermissionWhenUserHasNoPermissions() {
        // Given
        when(userMapper.selectPermissionsByUserId(1L)).thenReturn(new ArrayList<>());

        // When
        boolean result = permissionService.checkPermission(1L, "system:user:add");

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("获取用户权限列表")
    void shouldGetUserPermissions() {
        // Given
        List<String> expectedPermissions = Arrays.asList("system", "system:user", "system:user:add");
        when(userMapper.selectPermissionsByUserId(1L)).thenReturn(expectedPermissions);

        // When
        List<String> result = permissionService.getUserPermissions(1L);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("system"));
        assertTrue(result.contains("system:user"));
        assertTrue(result.contains("system:user:add"));
    }

    @Test
    @DisplayName("删除权限 - 有子权限时不允许删除")
    void shouldNotDeletePermissionWithChildren() {
        // Given
        when(permissionMapper.selectById(1L)).thenReturn(rootPermission);
        when(permissionMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(2L); // 有2个子权限

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> permissionService.deletePermission(1L));
        assertEquals(SystemErrorCode.PERMISSION_HAS_CHILDREN, exception.getCode());

        verify(permissionMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("删除权限 - 无子权限时正常删除")
    void shouldDeletePermissionWithoutChildren() {
        // Given
        when(permissionMapper.selectById(4L)).thenReturn(grandChildPermission);
        when(permissionMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L); // 没有子权限
        when(permissionMapper.deleteById(4L)).thenReturn(1);

        // When
        assertDoesNotThrow(() -> permissionService.deletePermission(4L));

        // Then
        verify(permissionMapper).deleteById(4L);
    }

    @Test
    @DisplayName("删除权限 - 权限不存在时抛出异常")
    void shouldThrowWhenDeleteNonExistentPermission() {
        // Given
        when(permissionMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> permissionService.deletePermission(999L));
        assertEquals(SystemErrorCode.PERMISSION_NOT_FOUND, exception.getCode());

        verify(permissionMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("删除权限 - 已删除权限不能再次删除")
    void shouldThrowWhenDeleteAlreadyDeletedPermission() {
        // Given
        rootPermission.setIsDeleted(1);
        when(permissionMapper.selectById(1L)).thenReturn(rootPermission);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> permissionService.deletePermission(1L));
        assertEquals(SystemErrorCode.PERMISSION_NOT_FOUND, exception.getCode());

        verify(permissionMapper, never()).deleteById(anyLong());
    }
}
