package com.fmc.erp.system.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.system.dto.ChangePasswordDTO;
import com.fmc.erp.system.dto.UserCreateDTO;
import com.fmc.erp.system.entity.UserEntity;
import com.fmc.erp.system.mapper.UserMapper;
import com.fmc.erp.system.mapper.UserRoleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 用户服务实现类单元测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("用户服务测试")
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserRoleMapper userRoleMapper;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @InjectMocks
    private UserServiceImpl userService;

    private UserEntity testUser;
    private UserCreateDTO createDTO;
    private ChangePasswordDTO changePasswordDTO;

    @BeforeEach
    void setUp() {
        // 准备测试用户
        testUser = new UserEntity();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword(BCrypt.hashpw("oldPassword123", BCrypt.gensalt(10)));
        testUser.setRealName("测试用户");
        testUser.setStatus(1);
        testUser.setIsDeleted(0);

        // 准备创建用户DTO
        createDTO = new UserCreateDTO();
        createDTO.setUsername("newuser");
        createDTO.setPassword("password123");
        createDTO.setRealName("新用户");
        createDTO.setPhone("13800138000");
        createDTO.setRoleIds(Arrays.asList(1L, 2L));

        // 准备修改密码DTO
        changePasswordDTO = new ChangePasswordDTO();
        changePasswordDTO.setOldPassword("oldPassword123");
        changePasswordDTO.setNewPassword("newPassword456");
        changePasswordDTO.setConfirmPassword("newPassword456");
    }

    @Test
    @DisplayName("创建用户成功")
    void shouldCreateUserSuccessfully() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
            when(userMapper.insert(any(UserEntity.class))).thenAnswer(invocation -> {
                UserEntity user = invocation.getArgument(0);
                user.setId(100L);
                return 1;
            });
            when(userRoleMapper.insert(any())).thenReturn(1);

            // When
            assertDoesNotThrow(() -> userService.createUser(createDTO));

            // Then
            verify(userMapper).selectCount(any(LambdaQueryWrapper.class));
            verify(userMapper).insert(any(UserEntity.class));
            verify(userRoleMapper, times(2)).insert(any()); // 2个角色
        }
    }

    @Test
    @DisplayName("创建用户失败 - 用户名已存在")
    void shouldThrowWhenUsernameExists() {
        // Given
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> userService.createUser(createDTO));
        assertEquals(ResultCodeEnum.USERNAME_EXISTS.getCode(), exception.getCode());

        verify(userMapper, never()).insert(any(UserEntity.class));
    }

    @Test
    @DisplayName("修改密码成功")
    void shouldChangePasswordSuccessfully() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserId).thenReturn(1L);
            when(userMapper.selectById(1L)).thenReturn(testUser);
            when(userMapper.updateById(any(UserEntity.class))).thenReturn(1);
            when(stringRedisTemplate.delete(anyString())).thenReturn(true);

            // When
            assertDoesNotThrow(() -> userService.changePassword(changePasswordDTO));

            // Then
            verify(userMapper).selectById(1L);
            verify(userMapper).updateById(any(UserEntity.class));
            verify(stringRedisTemplate).delete(anyString());
        }
    }

    @Test
    @DisplayName("修改密码失败 - 原密码错误")
    void shouldThrowWhenOldPasswordWrong() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserId).thenReturn(1L);
            when(userMapper.selectById(1L)).thenReturn(testUser);
            changePasswordDTO.setOldPassword("wrongOldPassword");

            // When & Then
            BizException exception = assertThrows(BizException.class, () -> userService.changePassword(changePasswordDTO));
            assertEquals(ResultCodeEnum.OLD_PASSWORD_ERROR.getCode(), exception.getCode());

            verify(userMapper, never()).updateById(any(UserEntity.class));
        }
    }

    @Test
    @DisplayName("修改密码失败 - 新密码与原密码相同")
    void shouldThrowWhenNewPasswordSameAsOld() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserId).thenReturn(1L);
            when(userMapper.selectById(1L)).thenReturn(testUser);
            changePasswordDTO.setNewPassword("oldPassword123");
            changePasswordDTO.setConfirmPassword("oldPassword123");

            // When & Then
            BizException exception = assertThrows(BizException.class, () -> userService.changePassword(changePasswordDTO));
            assertEquals(ResultCodeEnum.NEW_PASSWORD_SAME.getCode(), exception.getCode());

            verify(userMapper, never()).updateById(any(UserEntity.class));
        }
    }

    @Test
    @DisplayName("切换用户状态 - 启用变禁用")
    void shouldToggleUserStatusToDisabled() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            testUser.setStatus(1); // 当前启用
            when(userMapper.selectById(1L)).thenReturn(testUser);
            when(userMapper.updateById(any(UserEntity.class))).thenReturn(1);
            when(stringRedisTemplate.delete(anyString())).thenReturn(true);

            // When
            userService.toggleUserStatus(1L);

            // Then
            verify(userMapper).selectById(1L);
            verify(userMapper).updateById(argThat(user -> user.getStatus() == 0));
            verify(stringRedisTemplate).delete(anyString()); // 禁用时应清除Token
        }
    }

    @Test
    @DisplayName("切换用户状态 - 禁用变启用")
    void shouldToggleUserStatusToEnabled() {
        // Given
        try (MockedStatic<SecurityUtil> securityUtil = mockStatic(SecurityUtil.class)) {
            securityUtil.when(SecurityUtil::getCurrentUserIdOrSystem).thenReturn(1L);
            testUser.setStatus(0); // 当前禁用
            when(userMapper.selectById(1L)).thenReturn(testUser);
            when(userMapper.updateById(any(UserEntity.class))).thenReturn(1);

            // When
            userService.toggleUserStatus(1L);

            // Then
            verify(userMapper).selectById(1L);
            verify(userMapper).updateById(argThat(user -> user.getStatus() == 1));
            verify(stringRedisTemplate, never()).delete(anyString()); // 启用时不清除Token
        }
    }

    @Test
    @DisplayName("切换用户状态失败 - 用户不存在")
    void shouldThrowWhenToggleStatusForNonExistentUser() {
        // Given
        when(userMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> userService.toggleUserStatus(999L));
        assertEquals(ResultCodeEnum.USER_NOT_FOUND.getCode(), exception.getCode());

        verify(userMapper, never()).updateById(any(UserEntity.class));
    }

    @Test
    @DisplayName("切换用户状态失败 - 用户已删除")
    void shouldThrowWhenToggleStatusForDeletedUser() {
        // Given
        testUser.setIsDeleted(1);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> userService.toggleUserStatus(1L));
        assertEquals(ResultCodeEnum.USER_NOT_FOUND.getCode(), exception.getCode());

        verify(userMapper, never()).updateById(any(UserEntity.class));
    }
}
