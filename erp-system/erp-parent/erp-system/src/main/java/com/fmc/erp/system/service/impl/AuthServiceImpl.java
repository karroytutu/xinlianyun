package com.fmc.erp.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.JwtUtil;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.system.dto.LoginDTO;
import com.fmc.erp.system.entity.MenuEntity;
import com.fmc.erp.system.entity.RoleEntity;
import com.fmc.erp.system.entity.UserEntity;
import com.fmc.erp.system.mapper.MenuMapper;
import com.fmc.erp.system.mapper.RoleMapper;
import com.fmc.erp.system.mapper.UserMapper;
import com.fmc.erp.system.service.IAuthService;
import com.fmc.erp.system.vo.LoginVO;
import com.fmc.erp.system.vo.MenuTreeVO;
import com.fmc.erp.system.vo.UserInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 认证服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    /**
     * AccessToken有效期：2小时（秒）
     */
    private static final long ACCESS_TOKEN_EXPIRE = 2 * 60 * 60;

    /**
     * RefreshToken有效期：7天（秒）
     */
    private static final long REFRESH_TOKEN_EXPIRE = 7 * 24 * 60 * 60;

    /**
     * Redis AccessToken缓存Key前缀
     */
    private static final String TOKEN_KEY_PREFIX = "erp:system:user:token:";

    /**
     * Redis RefreshToken缓存Key前缀
     */
    private static final String REFRESH_TOKEN_KEY_PREFIX = "erp:system:user:refresh:";

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final MenuMapper menuMapper;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate stringRedisTemplate;
    private final HttpServletRequest request;

    @Override
    public LoginVO login(LoginDTO dto) {
        log.info("用户登录: username={}", dto.getUsername());

        // 1. 根据用户名查询用户
        UserEntity user = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserEntity>()
                        .eq(UserEntity::getUsername, dto.getUsername())
                        .eq(UserEntity::getIsDeleted, 0)
        );

        // 2. 检查用户是否存在
        if (user == null) {
            log.warn("登录失败: 用户名不存在, username={}", dto.getUsername());
            throw new BizException(ResultCodeEnum.USERNAME_OR_PASSWORD_ERROR);
        }

        // 3. 校验密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            log.warn("登录失败: 密码错误, username={}", dto.getUsername());
            throw new BizException(ResultCodeEnum.USERNAME_OR_PASSWORD_ERROR);
        }

        // 4. 检查用户状态
        if (user.getStatus() != 1) {
            log.warn("登录失败: 用户已被禁用, username={}", dto.getUsername());
            throw new BizException(ResultCodeEnum.USER_DISABLED);
        }

        // 5. 生成Token
        Map<String, Object> accessClaims = new HashMap<>();
        accessClaims.put("tokenType", "access");
        String accessToken = jwtUtil.generateToken(user.getId(), user.getUsername(), accessClaims);

        Map<String, Object> refreshClaims = new HashMap<>();
        refreshClaims.put("tokenType", "refresh");
        String refreshToken = generateRefreshToken(user.getId(), user.getUsername());

        // 6. Token缓存到Redis
        String tokenKey = TOKEN_KEY_PREFIX + user.getId();
        String refreshTokenKey = REFRESH_TOKEN_KEY_PREFIX + user.getId();
        stringRedisTemplate.opsForValue().set(tokenKey, accessToken, ACCESS_TOKEN_EXPIRE, TimeUnit.SECONDS);
        stringRedisTemplate.opsForValue().set(refreshTokenKey, refreshToken, REFRESH_TOKEN_EXPIRE, TimeUnit.SECONDS);

        // 7. 更新最后登录时间和IP
        String clientIp = getClientIp();
        user.setLastLoginAt(LocalDateTime.now());
        user.setLastLoginIp(clientIp);
        userMapper.updateById(user);

        log.info("登录成功: userId={}, username={}", user.getId(), user.getUsername());

        // 8. 组装LoginVO
        LoginVO loginVO = new LoginVO();
        loginVO.setAccessToken(accessToken);
        loginVO.setRefreshToken(refreshToken);
        loginVO.setExpiresIn(ACCESS_TOKEN_EXPIRE);
        loginVO.setUserInfo(buildUserInfoVO(user));

        return loginVO;
    }

    @Override
    public void logout() {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId != null) {
            // 删除 accessToken 和 refreshToken 缓存
            String tokenKey = TOKEN_KEY_PREFIX + userId;
            String refreshTokenKey = REFRESH_TOKEN_KEY_PREFIX + userId;
            stringRedisTemplate.delete(tokenKey);
            stringRedisTemplate.delete(refreshTokenKey);
            log.info("用户登出: userId={}", userId);
        }
    }

    @Override
    public LoginVO refreshToken(String refreshToken) {
        log.info("刷新Token");

        // 1. 验证refreshToken格式
        if (!jwtUtil.validateToken(refreshToken)) {
            log.warn("刷新Token失败: Token无效");
            throw new BizException(ResultCodeEnum.TOKEN_INVALID);
        }

        // 2. 解析refreshToken获取claims
        io.jsonwebtoken.Claims claims = jwtUtil.parseToken(refreshToken);
        Long userId = jwtUtil.getUserId(refreshToken);
        String username = jwtUtil.getUsername(refreshToken);

        // 3. 校验tokenType是否为refresh
        String tokenType = (String) claims.get("tokenType");
        if (!"refresh".equals(tokenType)) {
            log.warn("刷新Token失败: Token类型错误, tokenType={}", tokenType);
            throw new BizException(ResultCodeEnum.TOKEN_INVALID);
        }

        // 4. 检查Redis中是否存在refreshToken缓存（防止已登出）
        String refreshTokenKey = REFRESH_TOKEN_KEY_PREFIX + userId;
        String cachedRefreshToken = stringRedisTemplate.opsForValue().get(refreshTokenKey);
        if (cachedRefreshToken == null || !cachedRefreshToken.equals(refreshToken)) {
            log.warn("刷新Token失败: RefreshToken已失效或已被登出");
            throw new BizException(ResultCodeEnum.TOKEN_INVALID);
        }

        // 5. 查询用户
        UserEntity user = userMapper.selectById(userId);
        if (user == null || user.getIsDeleted() == 1) {
            log.warn("刷新Token失败: 用户不存在");
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 6. 检查用户状态
        if (user.getStatus() != 1) {
            log.warn("刷新Token失败: 用户已被禁用");
            throw new BizException(ResultCodeEnum.USER_DISABLED);
        }

        // 7. 生成新的accessToken
        Map<String, Object> accessClaims = new HashMap<>();
        accessClaims.put("tokenType", "access");
        String newAccessToken = jwtUtil.generateToken(userId, username, accessClaims);

        // 8. 更新Redis缓存
        String tokenKey = TOKEN_KEY_PREFIX + userId;
        stringRedisTemplate.opsForValue().set(tokenKey, newAccessToken, ACCESS_TOKEN_EXPIRE, TimeUnit.SECONDS);

        log.info("刷新Token成功: userId={}", userId);

        // 9. 组装LoginVO
        LoginVO loginVO = new LoginVO();
        loginVO.setAccessToken(newAccessToken);
        loginVO.setRefreshToken(refreshToken);
        loginVO.setExpiresIn(ACCESS_TOKEN_EXPIRE);
        loginVO.setUserInfo(buildUserInfoVO(user));

        return loginVO;
    }

    @Override
    public UserInfoVO getCurrentUserInfo() {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) {
            throw new BizException(ResultCodeEnum.AUTH_FAILED);
        }

        UserEntity user = userMapper.selectById(userId);
        if (user == null || user.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        return buildUserInfoVO(user);
    }

    /**
     * 构建用户信息VO
     *
     * @param user 用户实体
     * @return 用户信息VO
     */
    private UserInfoVO buildUserInfoVO(UserEntity user) {
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setId(user.getId());
        userInfoVO.setUsername(user.getUsername());
        userInfoVO.setRealName(user.getRealName());
        userInfoVO.setAvatar(user.getAvatar());

        // 查询用户角色编码列表
        List<Long> roleIds = userMapper.selectRoleIdsByUserId(user.getId());
        List<String> roleCodes = roleIds.stream()
                .map(roleId -> roleMapper.selectById(roleId))
                .filter(role -> role != null && role.getStatus() == 1)
                .map(RoleEntity::getRoleCode)
                .collect(Collectors.toList());
        userInfoVO.setRoles(roleCodes);

        // 查询用户权限编码列表
        List<String> permissions = userMapper.selectPermissionsByUserId(user.getId());
        userInfoVO.setPermissions(permissions);

        // 查询用户菜单树
        List<MenuEntity> menuEntities = menuMapper.selectMenusByUserId(user.getId());
        List<MenuTreeVO> menuTree = buildMenuTree(menuEntities);
        userInfoVO.setMenus(menuTree);

        return userInfoVO;
    }

    /**
     * 构建菜单树
     *
     * @param menuEntities 菜单实体列表
     * @return 菜单树VO列表
     */
    private List<MenuTreeVO> buildMenuTree(List<MenuEntity> menuEntities) {
        // 转换为VO
        List<MenuTreeVO> menuVOList = menuEntities.stream()
                .map(entity -> {
                    MenuTreeVO vo = new MenuTreeVO();
                    BeanUtil.copyProperties(entity, vo);
                    vo.setChildren(new ArrayList<>());
                    return vo;
                })
                .collect(Collectors.toList());

        // 构建树形结构
        Map<Long, MenuTreeVO> menuMap = menuVOList.stream()
                .collect(Collectors.toMap(MenuTreeVO::getId, m -> m));

        return menuVOList.stream()
                .filter(menu -> {
                    // 找到根节点（parentId为0或null）
                    Long parentId = menu.getParentId();
                    if (parentId != null && parentId != 0) {
                        MenuTreeVO parent = menuMap.get(parentId);
                        if (parent != null) {
                            parent.getChildren().add(menu);
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * 生成RefreshToken
     *
     * @param userId   用户ID
     * @param username 用户名
     * @return RefreshToken
     */
    private String generateRefreshToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("tokenType", "refresh");

        // 使用自定义过期时间生成refreshToken
        return jwtUtil.generateToken(userId, username, claims, REFRESH_TOKEN_EXPIRE);
    }

    /**
     * 获取客户端IP
     *
     * @return 客户端IP
     */
    private String getClientIp() {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
