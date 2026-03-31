package com.fmc.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.system.constant.SystemErrorCode;
import com.fmc.erp.system.dto.RoleCreateDTO;
import com.fmc.erp.system.dto.RolePermissionDTO;
import com.fmc.erp.system.dto.RoleQueryDTO;
import com.fmc.erp.system.dto.RoleUpdateDTO;
import com.fmc.erp.system.entity.RoleEntity;
import com.fmc.erp.system.entity.RolePermissionEntity;
import com.fmc.erp.system.entity.UserEntity;
import com.fmc.erp.system.entity.UserRoleEntity;
import com.fmc.erp.system.mapper.PermissionMapper;
import com.fmc.erp.system.mapper.RoleMapper;
import com.fmc.erp.system.mapper.RolePermissionMapper;
import com.fmc.erp.system.mapper.UserMapper;
import com.fmc.erp.system.mapper.UserRoleMapper;
import com.fmc.erp.system.service.IRoleService;
import com.fmc.erp.system.vo.PermissionVO;
import com.fmc.erp.system.vo.RoleDetailVO;
import com.fmc.erp.system.vo.RoleVO;
import com.fmc.erp.system.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements IRoleService {

    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final UserRoleMapper userRoleMapper;
    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;

    @Override
    public PageResult<RoleVO> pageRoles(RoleQueryDTO query) {
        // 构建分页参数
        int page = query.getPage() != null ? query.getPage() : 1;
        int size = query.getSize() != null ? query.getSize() : 10;
        Page<RoleEntity> pageParam = new Page<>(page, size);

        // 构建查询条件
        LambdaQueryWrapper<RoleEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleEntity::getIsDeleted, 0);
        if (StringUtils.isNotBlank(query.getRoleCode())) {
            wrapper.eq(RoleEntity::getRoleCode, query.getRoleCode());
        }
        if (StringUtils.isNotBlank(query.getRoleName())) {
            wrapper.like(RoleEntity::getRoleName, query.getRoleName());
        }
        if (query.getStatus() != null) {
            wrapper.eq(RoleEntity::getStatus, query.getStatus());
        }
        wrapper.orderByAsc(RoleEntity::getSortOrder);

        // 执行分页查询
        IPage<RoleEntity> rolePage = roleMapper.selectPage(pageParam, wrapper);

        // 转换为VO
        List<RoleVO> records = rolePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(records, rolePage.getTotal(), rolePage.getSize(), rolePage.getCurrent());
    }

    @Override
    public RoleDetailVO getRoleById(Long id) {
        // 查询角色
        RoleEntity entity = roleMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(SystemErrorCode.ROLE_NOT_FOUND, SystemErrorCode.MSG_ROLE_NOT_FOUND);
        }

        // 转换为详情VO
        RoleDetailVO detailVO = new RoleDetailVO();
        BeanUtils.copyProperties(entity, detailVO);

        // 查询角色关联的权限ID列表
        List<Long> permissionIds = roleMapper.selectPermissionIdsByRoleId(id);
        if (!permissionIds.isEmpty()) {
            // 查询权限详情
            List<PermissionVO> permissions = permissionIds.stream()
                    .map(permissionMapper::selectById)
                    .filter(p -> p != null && p.getIsDeleted() == 0 && p.getStatus() == 1)
                    .map(p -> {
                        PermissionVO vo = new PermissionVO();
                        BeanUtils.copyProperties(p, vo);
                        return vo;
                    })
                    .collect(Collectors.toList());
            detailVO.setPermissions(permissions);
        } else {
            detailVO.setPermissions(new ArrayList<>());
        }

        return detailVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleVO createRole(RoleCreateDTO dto) {
        // 校验角色编码唯一性
        LambdaQueryWrapper<RoleEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleEntity::getRoleCode, dto.getRoleCode())
                .eq(RoleEntity::getIsDeleted, 0);
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new BizException(SystemErrorCode.ROLE_CODE_EXISTS, SystemErrorCode.MSG_ROLE_CODE_EXISTS);
        }

        // 创建角色实体
        RoleEntity entity = new RoleEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1); // 默认启用

        // 保存
        roleMapper.insert(entity);

        log.info("创建角色成功: id={}, roleCode={}", entity.getId(), entity.getRoleCode());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleVO updateRole(RoleUpdateDTO dto) {
        // 查询角色
        RoleEntity entity = roleMapper.selectById(dto.getId());
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(SystemErrorCode.ROLE_NOT_FOUND, SystemErrorCode.MSG_ROLE_NOT_FOUND);
        }

        // 更新字段
        if (dto.getRoleName() != null) {
            entity.setRoleName(dto.getRoleName());
        }
        if (dto.getDataScope() != null) {
            entity.setDataScope(dto.getDataScope());
        }
        if (dto.getSortOrder() != null) {
            entity.setSortOrder(dto.getSortOrder());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        if (dto.getRemark() != null) {
            entity.setRemark(dto.getRemark());
        }

        // 保存
        roleMapper.updateById(entity);

        log.info("更新角色成功: id={}", entity.getId());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        // 查询角色
        RoleEntity entity = roleMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(SystemErrorCode.ROLE_NOT_FOUND, SystemErrorCode.MSG_ROLE_NOT_FOUND);
        }

        // 检查是否有关联用户
        LambdaQueryWrapper<UserRoleEntity> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(UserRoleEntity::getRoleId, id);
        if (userRoleMapper.selectCount(userRoleWrapper) > 0) {
            throw new BizException(SystemErrorCode.ROLE_HAS_USERS, SystemErrorCode.MSG_ROLE_HAS_USERS);
        }

        // 删除角色权限关联
        LambdaQueryWrapper<RolePermissionEntity> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.eq(RolePermissionEntity::getRoleId, id);
        rolePermissionMapper.delete(rpWrapper);

        // 软删除角色
        roleMapper.deleteById(id);

        log.info("删除角色成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(RolePermissionDTO dto) {
        Long roleId = dto.getRoleId();

        // 查询角色是否存在
        RoleEntity entity = roleMapper.selectById(roleId);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(SystemErrorCode.ROLE_NOT_FOUND, SystemErrorCode.MSG_ROLE_NOT_FOUND);
        }

        // 删除旧的角色权限关联
        LambdaQueryWrapper<RolePermissionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermissionEntity::getRoleId, roleId);
        rolePermissionMapper.delete(wrapper);

        // 批量插入新的角色权限关联
        List<Long> permissionIds = dto.getPermissionIds();
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                RolePermissionEntity rpEntity = new RolePermissionEntity();
                rpEntity.setRoleId(roleId);
                rpEntity.setPermissionId(permissionId);
                rolePermissionMapper.insert(rpEntity);
            }
        }

        log.info("分配权限成功: roleId={}, permissionCount={}", roleId, 
                permissionIds != null ? permissionIds.size() : 0);
    }

    @Override
    public List<UserVO> listRoleUsers(Long roleId) {
        // 查询角色是否存在
        RoleEntity entity = roleMapper.selectById(roleId);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(SystemErrorCode.ROLE_NOT_FOUND, SystemErrorCode.MSG_ROLE_NOT_FOUND);
        }

        // 查询角色关联的用户ID列表
        LambdaQueryWrapper<UserRoleEntity> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRoleEntity::getRoleId, roleId);
        List<UserRoleEntity> userRoles = userRoleMapper.selectList(urWrapper);

        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询用户列表
        List<Long> userIds = userRoles.stream()
                .map(UserRoleEntity::getUserId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<UserEntity> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.in(UserEntity::getId, userIds)
                .eq(UserEntity::getIsDeleted, 0);
        List<UserEntity> users = userMapper.selectList(userWrapper);

        // 转换为VO
        return users.stream()
                .map(this::convertUserToVO)
                .collect(Collectors.toList());
    }

    /**
     * 转换实体为VO
     */
    private RoleVO convertToVO(RoleEntity entity) {
        RoleVO vo = new RoleVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    /**
     * 转换用户实体为VO
     */
    private UserVO convertUserToVO(UserEntity entity) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
