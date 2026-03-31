package com.fmc.erp.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.system.dto.ChangePasswordDTO;
import com.fmc.erp.system.dto.ResetPasswordDTO;
import com.fmc.erp.system.dto.UserCreateDTO;
import com.fmc.erp.system.dto.UserQueryDTO;
import com.fmc.erp.system.dto.UserUpdateDTO;
import com.fmc.erp.system.entity.UserEntity;
import com.fmc.erp.system.entity.UserRoleEntity;
import com.fmc.erp.system.mapper.UserMapper;
import com.fmc.erp.system.mapper.UserRoleMapper;
import com.fmc.erp.system.service.IUserService;
import com.fmc.erp.system.vo.UserDetailVO;
import com.fmc.erp.system.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    /**
     * Redis Token缓存Key前缀
     */
    private static final String TOKEN_KEY_PREFIX = "erp:system:user:token:";

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public PageResult<UserVO> pageUsers(UserQueryDTO dto) {
        // 构建分页对象
        int pageNum = dto.getPage() != null && dto.getPage() > 0 ? dto.getPage() : 1;
        int pageSize = dto.getSize() != null && dto.getSize() > 0 ? dto.getSize() : 10;
        Page<UserEntity> page = new Page<>(pageNum, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<UserEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(UserEntity::getIsDeleted, 0);

        // 用户名模糊查询
        if (StrUtil.isNotBlank(dto.getUsername())) {
            wrapper.like(UserEntity::getUsername, dto.getUsername());
        }

        // 真实姓名模糊查询
        if (StrUtil.isNotBlank(dto.getRealName())) {
            wrapper.like(UserEntity::getRealName, dto.getRealName());
        }

        // 手机号精确查询
        if (StrUtil.isNotBlank(dto.getPhone())) {
            wrapper.eq(UserEntity::getPhone, dto.getPhone());
        }

        // 状态查询
        if (dto.getStatus() != null) {
            wrapper.eq(UserEntity::getStatus, dto.getStatus());
        }

        // 组织ID查询
        if (dto.getOrgId() != null) {
            wrapper.eq(UserEntity::getOrgId, dto.getOrgId());
        }

        // 排序
        wrapper.orderByDesc(UserEntity::getCreatedAt);

        // 执行查询
        IPage<UserEntity> entityPage = userMapper.selectPage(page, wrapper);

        // 转换为VO
        List<UserVO> voList = entityPage.getRecords().stream()
                .map(this::convertToUserVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, entityPage.getTotal(), entityPage.getSize(), entityPage.getCurrent());
    }

    @Override
    public UserDetailVO getUserById(Long id) {
        UserDetailVO detailVO = userMapper.selectUserDetailById(id);
        if (detailVO == null) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }
        return detailVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(UserCreateDTO dto) {
        log.info("创建用户: username={}", dto.getUsername());

        // 1. 校验用户名唯一性
        checkUsernameUnique(dto.getUsername(), null);

        // 2. 密码BCrypt加密
        String encryptedPassword = BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt(10));

        // 3. 创建用户实体
        UserEntity user = new UserEntity();
        BeanUtil.copyProperties(dto, user);
        user.setPassword(encryptedPassword);
        user.setStatus(1); // 默认启用
        user.setPwdUpdatedAt(LocalDateTime.now());
        user.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        user.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        // 4. 保存用户
        userMapper.insert(user);

        // 5. 保存用户角色关联
        if (!CollectionUtils.isEmpty(dto.getRoleIds())) {
            saveUserRoles(user.getId(), dto.getRoleIds());
        }

        log.info("创建用户成功: userId={}, username={}", user.getId(), user.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserUpdateDTO dto) {
        log.info("更新用户: userId={}", dto.getId());

        // 1. 校验用户存在
        UserEntity user = userMapper.selectById(dto.getId());
        if (user == null || user.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 2. 更新用户基本信息
        BeanUtil.copyProperties(dto, user);
        user.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        userMapper.updateById(user);

        // 3. 更新用户角色关联（先删除旧关联，再插入新关联）
        if (dto.getRoleIds() != null) {
            // 删除旧角色关联
            userRoleMapper.delete(
                    Wrappers.<UserRoleEntity>lambdaQuery()
                            .eq(UserRoleEntity::getUserId, dto.getId())
            );

            // 插入新角色关联
            if (!CollectionUtils.isEmpty(dto.getRoleIds())) {
                saveUserRoles(dto.getId(), dto.getRoleIds());
            }
        }

        log.info("更新用户成功: userId={}", dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        log.info("删除用户: userId={}", id);

        // 1. 校验用户存在
        UserEntity user = userMapper.selectById(id);
        if (user == null || user.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 2. 软删除用户
        user.setIsDeleted(1);
        user.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        userMapper.updateById(user);

        // 3. 删除用户角色关联
        userRoleMapper.delete(
                Wrappers.<UserRoleEntity>lambdaQuery()
                        .eq(UserRoleEntity::getUserId, id)
        );

        // 4. 清除用户Token缓存（强制登出）
        String tokenKey = TOKEN_KEY_PREFIX + id;
        stringRedisTemplate.delete(tokenKey);

        log.info("删除用户成功: userId={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(ResetPasswordDTO dto) {
        log.info("重置密码: userId={}", dto.getUserId());

        // 1. 校验用户存在
        UserEntity user = userMapper.selectById(dto.getUserId());
        if (user == null || user.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 2. BCrypt加密新密码
        String encryptedPassword = BCrypt.hashpw(dto.getNewPassword(), BCrypt.gensalt(10));

        // 3. 更新密码
        user.setPassword(encryptedPassword);
        user.setPwdUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        userMapper.updateById(user);

        // 4. 清除用户Token缓存（强制重新登录）
        String tokenKey = TOKEN_KEY_PREFIX + dto.getUserId();
        stringRedisTemplate.delete(tokenKey);

        log.info("重置密码成功: userId={}", dto.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ChangePasswordDTO dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) {
            throw new BizException(ResultCodeEnum.AUTH_FAILED);
        }

        log.info("修改密码: userId={}", userId);

        // 1. 查询用户
        UserEntity user = userMapper.selectById(userId);
        if (user == null || user.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 2. 验证原密码正确
        if (!BCrypt.checkpw(dto.getOldPassword(), user.getPassword())) {
            throw new BizException(ResultCodeEnum.OLD_PASSWORD_ERROR);
        }

        // 3. 检查新密码是否与原密码相同
        if (BCrypt.checkpw(dto.getNewPassword(), user.getPassword())) {
            throw new BizException(ResultCodeEnum.NEW_PASSWORD_SAME);
        }

        // 4. 检查新密码与确认密码是否一致
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BizException(ResultCodeEnum.PARAM_ERROR, "新密码与确认密码不一致");
        }

        // 5. BCrypt加密新密码
        String encryptedPassword = BCrypt.hashpw(dto.getNewPassword(), BCrypt.gensalt(10));

        // 6. 更新密码
        user.setPassword(encryptedPassword);
        user.setPwdUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(userId);
        userMapper.updateById(user);

        // 7. 清除用户Token缓存（强制重新登录）
        String tokenKey = TOKEN_KEY_PREFIX + userId;
        stringRedisTemplate.delete(tokenKey);

        log.info("修改密码成功: userId={}", userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleUserStatus(Long id) {
        log.info("切换用户状态: userId={}", id);

        // 1. 校验用户存在
        UserEntity user = userMapper.selectById(id);
        if (user == null || user.getIsDeleted() == 1) {
            throw new BizException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 2. 切换状态
        Integer newStatus = user.getStatus() == 1 ? 0 : 1;
        user.setStatus(newStatus);
        user.setUpdatedBy(SecurityUtil.getCurrentUserIdOrSystem());
        userMapper.updateById(user);

        // 3. 如果禁用用户，清除Token缓存（强制登出）
        if (newStatus == 0) {
            String tokenKey = TOKEN_KEY_PREFIX + id;
            stringRedisTemplate.delete(tokenKey);
        }

        log.info("切换用户状态成功: userId={}, newStatus={}", id, newStatus);
    }

    /**
     * 校验用户名唯一性
     *
     * @param username 用户名
     * @param userId   用户ID（更新时传入，排除自身）
     */
    private void checkUsernameUnique(String username, Long userId) {
        LambdaQueryWrapper<UserEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(UserEntity::getUsername, username)
                .eq(UserEntity::getIsDeleted, 0);

        if (userId != null) {
            wrapper.ne(UserEntity::getId, userId);
        }

        Long count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BizException(ResultCodeEnum.USERNAME_EXISTS);
        }
    }

    /**
     * 保存用户角色关联
     *
     * @param userId  用户ID
     * @param roleIds 角色ID列表
     */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        Long currentUserId = SecurityUtil.getCurrentUserIdOrSystem();
        for (Long roleId : roleIds) {
            UserRoleEntity userRole = new UserRoleEntity();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRole.setCreatedBy(currentUserId);
            userRole.setUpdatedBy(currentUserId);
            userRoleMapper.insert(userRole);
        }
    }

    /**
     * 转换为UserVO
     *
     * @param entity 用户实体
     * @return 用户VO
     */
    private UserVO convertToUserVO(UserEntity entity) {
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(entity, vo);
        return vo;
    }
}
