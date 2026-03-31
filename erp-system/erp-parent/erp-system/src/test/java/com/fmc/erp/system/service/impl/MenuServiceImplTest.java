package com.fmc.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.system.constant.SystemErrorCode;
import com.fmc.erp.system.entity.MenuEntity;
import com.fmc.erp.system.mapper.MenuMapper;
import com.fmc.erp.system.vo.MenuTreeVO;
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
 * 菜单服务实现类单元测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("菜单服务测试")
class MenuServiceImplTest {

    @Mock
    private MenuMapper menuMapper;

    @InjectMocks
    private MenuServiceImpl menuService;

    private MenuEntity rootMenu;
    private MenuEntity childMenu1;
    private MenuEntity childMenu2;
    private MenuEntity grandChildMenu;

    @BeforeEach
    void setUp() {
        // 准备根菜单
        rootMenu = new MenuEntity();
        rootMenu.setId(1L);
        rootMenu.setMenuCode("system");
        rootMenu.setMenuName("系统管理");
        rootMenu.setMenuType(1);
        rootMenu.setParentId(0L);
        rootMenu.setSortOrder(1);
        rootMenu.setStatus(1);
        rootMenu.setIsDeleted(0);

        // 准备子菜单1
        childMenu1 = new MenuEntity();
        childMenu1.setId(2L);
        childMenu1.setMenuCode("user");
        childMenu1.setMenuName("用户管理");
        childMenu1.setMenuType(2);
        childMenu1.setParentId(1L);
        childMenu1.setSortOrder(1);
        childMenu1.setStatus(1);
        childMenu1.setIsDeleted(0);

        // 准备子菜单2
        childMenu2 = new MenuEntity();
        childMenu2.setId(3L);
        childMenu2.setMenuCode("role");
        childMenu2.setMenuName("角色管理");
        childMenu2.setMenuType(2);
        childMenu2.setParentId(1L);
        childMenu2.setSortOrder(2);
        childMenu2.setStatus(1);
        childMenu2.setIsDeleted(0);

        // 准备孙菜单
        grandChildMenu = new MenuEntity();
        grandChildMenu.setId(4L);
        grandChildMenu.setMenuCode("user_add");
        grandChildMenu.setMenuName("新增用户");
        grandChildMenu.setMenuType(3);
        grandChildMenu.setParentId(2L);
        grandChildMenu.setSortOrder(1);
        grandChildMenu.setStatus(1);
        grandChildMenu.setIsDeleted(0);
    }

    @Test
    @DisplayName("构建菜单树 - 正常构建多级菜单")
    void shouldBuildMenuTree() {
        // Given
        List<MenuEntity> allMenus = Arrays.asList(rootMenu, childMenu1, childMenu2, grandChildMenu);
        when(menuMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(allMenus);

        // When
        List<MenuTreeVO> result = menuService.getMenuTree();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size()); // 只有一个根节点

        MenuTreeVO rootNode = result.get(0);
        assertEquals("system", rootNode.getMenuCode());
        assertEquals("系统管理", rootNode.getMenuName());

        // 检查子节点
        assertNotNull(rootNode.getChildren());
        assertEquals(2, rootNode.getChildren().size());

        // 检查第一个子节点（用户管理）
        MenuTreeVO userNode = rootNode.getChildren().stream()
                .filter(m -> "user".equals(m.getMenuCode()))
                .findFirst()
                .orElse(null);
        assertNotNull(userNode);
        assertEquals("用户管理", userNode.getMenuName());

        // 检查孙节点
        assertNotNull(userNode.getChildren());
        assertEquals(1, userNode.getChildren().size());
        assertEquals("user_add", userNode.getChildren().get(0).getMenuCode());
    }

    @Test
    @DisplayName("构建菜单树 - 空菜单列表返回空树")
    void shouldReturnEmptyTreeWhenNoMenus() {
        // Given
        when(menuMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        // When
        List<MenuTreeVO> result = menuService.getMenuTree();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("删除菜单 - 有子菜单时不允许删除")
    void shouldNotDeleteMenuWithChildren() {
        // Given
        when(menuMapper.selectById(1L)).thenReturn(rootMenu);
        when(menuMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(2L); // 有2个子菜单

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> menuService.deleteMenu(1L));
        assertEquals(SystemErrorCode.MENU_HAS_CHILDREN, exception.getCode());

        verify(menuMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("删除菜单 - 无子菜单时正常删除")
    void shouldDeleteMenuWithoutChildren() {
        // Given
        when(menuMapper.selectById(4L)).thenReturn(grandChildMenu);
        when(menuMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L); // 没有子菜单
        when(menuMapper.deleteById(4L)).thenReturn(1);

        // When
        assertDoesNotThrow(() -> menuService.deleteMenu(4L));

        // Then
        verify(menuMapper).deleteById(4L);
    }

    @Test
    @DisplayName("删除菜单 - 菜单不存在时抛出异常")
    void shouldThrowWhenDeleteNonExistentMenu() {
        // Given
        when(menuMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> menuService.deleteMenu(999L));
        assertEquals(SystemErrorCode.MENU_NOT_FOUND, exception.getCode());

        verify(menuMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("删除菜单 - 已删除菜单不能再次删除")
    void shouldThrowWhenDeleteAlreadyDeletedMenu() {
        // Given
        rootMenu.setIsDeleted(1);
        when(menuMapper.selectById(1L)).thenReturn(rootMenu);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> menuService.deleteMenu(1L));
        assertEquals(SystemErrorCode.MENU_NOT_FOUND, exception.getCode());

        verify(menuMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("获取用户菜单树")
    void shouldGetUserMenuTree() {
        // Given
        List<MenuEntity> userMenus = Arrays.asList(rootMenu, childMenu1);
        when(menuMapper.selectMenusByUserId(1L)).thenReturn(userMenus);

        // When
        List<MenuTreeVO> result = menuService.getUserMenuTree(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("system", result.get(0).getMenuCode());
        assertEquals(1, result.get(0).getChildren().size());
        assertEquals("user", result.get(0).getChildren().get(0).getMenuCode());
    }
}
