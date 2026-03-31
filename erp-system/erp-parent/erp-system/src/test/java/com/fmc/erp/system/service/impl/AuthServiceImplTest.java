package com.fmc.erp.system.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.JwtUtil;
import com.fmc.erp.system.dto.LoginDTO;
import com.fmc.erp.system.entity.UserEntity;
import com.fmc.erp.system.mapper.MenuMapper;
import com.fmc.erp.system.mapper.RoleMapper;
import com.fmc.erp.system.mapper.UserMapper;
import com.fmc.erp.system.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 认证服务实现类单元测试
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("认证服务测试")
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private RoleMapper roleMapper;

    @Mock
    private MenuMapper menuMapper;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private AuthServiceImpl authService;

    private UserEntity testUser;
    private LoginDTO loginDTO;

    @BeforeEach
    void setUp() {
        // 准备测试用户
        testUser = new UserEntity();
        testUser.setId(1L);
        testUser.setUsername("admin");
        testUser.setPassword(BCrypt.hashpw("password123", BCrypt.gensalt(10)));
        testUser.setRealName("管理员");
        testUser.setStatus(1);
        testUser.setIsDeleted(0);

        // 准备登录DTO
        loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("password123");
    }

    @Test
    @DisplayName("正常登录 - 登录成功返回Token")
    void shouldLoginSuccessfully() {
        // Given
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(jwtUtil.generateToken(anyLong(), anyString(), anyMap())).thenReturn("mock-access-token");
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(request.getHeader(anyString())).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(userMapper.updateById(any(UserEntity.class))).thenReturn(1);
        when(userMapper.selectRoleIdsByUserId(anyLong())).thenReturn(Collections.emptyList());
        when(userMapper.selectPermissionsByUserId(anyLong())).thenReturn(Collections.emptyList());
        when(menuMapper.selectMenusByUserId(anyLong())).thenReturn(Collections.emptyList());

        // When
        LoginVO result = authService.login(loginDTO);

        // Then
        assertNotNull(result);
        assertNotNull(result.getAccessToken());
        assertNotNull(result.getRefreshToken());
        assertEquals("mock-access-token", result.getAccessToken());
        assertNotNull(result.getUserInfo());
        assertEquals("admin", result.getUserInfo().getUsername());

        verify(userMapper).selectOne(any(LambdaQueryWrapper.class));
        verify(stringRedisTemplate.opsForValue()).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));
        verify(userMapper).updateById(any(UserEntity.class));
    }

    @Test
    @DisplayName("登录失败 - 用户名不存在")
    void shouldThrowWhenUsernameNotFound() {
        // Given
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> authService.login(loginDTO));
        assertEquals(ResultCodeEnum.USERNAME_OR_PASSWORD_ERROR.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("登录失败 - 密码错误")
    void shouldThrowWhenPasswordWrong() {
        // Given
        loginDTO.setPassword("wrongPassword");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> authService.login(loginDTO));
        assertEquals(ResultCodeEnum.USERNAME_OR_PASSWORD_ERROR.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("登录失败 - 用户被禁用")
    void shouldThrowWhenUserDisabled() {
        // Given
        testUser.setStatus(0); // 禁用状态
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> authService.login(loginDTO));
        assertEquals(ResultCodeEnum.USER_DISABLED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("正常登出 - 清除Token缓存")
    void shouldLogoutSuccessfully() {
        // Given
        try (MockedStatic<com.fmc.erp.common.util.SecurityUtil> securityUtil = mockStatic(com.fmc.erp.common.util.SecurityUtil.class)) {
            securityUtil.when(com.fmc.erp.common.util.SecurityUtil::getCurrentUserId).thenReturn(1L);
            when(stringRedisTemplate.delete(anyString())).thenReturn(true);

            // When
            authService.logout();

            // Then
            verify(stringRedisTemplate).delete("erp:system:user:token:1");
        }
    }

    @Test
    @DisplayName("登出 - 用户未登录时不报错")
    void shouldHandleLogoutWhenNotLoggedIn() {
        // Given
        try (MockedStatic<com.fmc.erp.common.util.SecurityUtil> securityUtil = mockStatic(com.fmc.erp.common.util.SecurityUtil.class)) {
            securityUtil.when(com.fmc.erp.common.util.SecurityUtil::getCurrentUserId).thenReturn(null);

            // When & Then - should not throw
            assertDoesNotThrow(() -> authService.logout());

            // Verify Redis delete was NOT called
            verify(stringRedisTemplate, never()).delete(anyString());
        }
    }
}
