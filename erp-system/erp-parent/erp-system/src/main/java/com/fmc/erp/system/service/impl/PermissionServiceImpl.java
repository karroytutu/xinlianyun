package com.fmc.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.system.constant.SystemErrorCode;
import com.fmc.erp.system.dto.PermissionCreateDTO;
import com.fmc.erp.system.dto.PermissionUpdateDTO;
import com.fmc.erp.system.entity.PermissionEntity;
import com.fmc.erp.system.mapper.PermissionMapper;
import com.fmc.erp.system.mapper.UserMapper;
import com.fmc.erp.system.service.IPermissionService;
import com.fmc.erp.system.vo.PermissionTreeVO;
import com.fmc.erp.system.vo.PermissionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements IPermissionService {

    private final PermissionMapper permissionMapper;
    private final UserMapper userMapper;

    @Override
    public List<PermissionTreeVO> getPermissionTree() {
        // 查询所有有效权限
        LambdaQueryWrapper<PermissionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PermissionEntity::getIsDeleted, 0)
                .eq(PermissionEntity::getStatus, 1)
                .orderByAsc(PermissionEntity::getSortOrder);
        List<PermissionEntity> allPermissions = permissionMapper.selectList(wrapper);

        if (allPermissions.isEmpty()) {
            return new ArrayList<>();
        }

        // 按 parentId 分组
        Map<Long, List<PermissionEntity>> parentMap = allPermissions.stream()
                .collect(Collectors.groupingBy(p -> p.getParentId() != null ? p.getParentId() : 0L));

        // 构建树形结构
        return buildPermissionTree(parentMap, 0L);
    }

    /**
     * 递归构建权限树
     *
     * @param parentMap 按parentId分组的权限Map
     * @param parentId  父ID
     * @return 权限树列表
     */
    private List<PermissionTreeVO> buildPermissionTree(Map<Long, List<PermissionEntity>> parentMap, Long parentId) {
        List<PermissionEntity> children = parentMap.get(parentId);
        if (children == null || children.isEmpty()) {
            return new ArrayList<>();
        }

        return children.stream()
                .map(entity -> {
                    PermissionTreeVO treeVO = new PermissionTreeVO();
                    BeanUtils.copyProperties(entity, treeVO);
                    // 递归构建子节点
                    treeVO.setChildren(buildPermissionTree(parentMap, entity.getId()));
                    return treeVO;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PermissionVO createPermission(PermissionCreateDTO dto) {
        // 校验权限编码唯一性
        LambdaQueryWrapper<PermissionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PermissionEntity::getPermissionCode, dto.getPermissionCode())
                .eq(PermissionEntity::getIsDeleted, 0);
        if (permissionMapper.selectCount(wrapper) > 0) {
            throw new BizException(SystemErrorCode.PERMISSION_CODE_EXISTS, SystemErrorCode.MSG_PERMISSION_CODE_EXISTS);
        }

        // 创建权限实体
        PermissionEntity entity = new PermissionEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1); // 默认启用

        // 处理父ID：null 转为 0
        if (entity.getParentId() == null) {
            entity.setParentId(0L);
        }

        // 保存
        permissionMapper.insert(entity);

        log.info("创建权限成功: id={}, permissionCode={}", entity.getId(), entity.getPermissionCode());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PermissionVO updatePermission(PermissionUpdateDTO dto) {
        // 查询权限
        PermissionEntity entity = permissionMapper.selectById(dto.getId());
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(SystemErrorCode.PERMISSION_NOT_FOUND, SystemErrorCode.MSG_PERMISSION_NOT_FOUND);
        }

        // 更新字段
        if (dto.getPermissionName() != null) {
            entity.setPermissionName(dto.getPermissionName());
        }
        if (dto.getPermissionType() != null) {
            entity.setPermissionType(dto.getPermissionType());
        }
        if (dto.getParentId() != null) {
            entity.setParentId(dto.getParentId());
        }
        if (dto.getMenuId() != null) {
            entity.setMenuId(dto.getMenuId());
        }
        if (dto.getApiPath() != null) {
            entity.setApiPath(dto.getApiPath());
        }
        if (dto.getSortOrder() != null) {
            entity.setSortOrder(dto.getSortOrder());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }

        // 保存
        permissionMapper.updateById(entity);

        log.info("更新权限成功: id={}", entity.getId());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Long id) {
        // 查询权限
        PermissionEntity entity = permissionMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(SystemErrorCode.PERMISSION_NOT_FOUND, SystemErrorCode.MSG_PERMISSION_NOT_FOUND);
        }

        // 检查是否有子权限
        LambdaQueryWrapper<PermissionEntity> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(PermissionEntity::getParentId, id)
                .eq(PermissionEntity::getIsDeleted, 0);
        if (permissionMapper.selectCount(childWrapper) > 0) {
            throw new BizException(SystemErrorCode.PERMISSION_HAS_CHILDREN, SystemErrorCode.MSG_PERMISSION_HAS_CHILDREN);
        }

        // 软删除权限
        permissionMapper.deleteById(id);

        log.info("删除权限成功: id={}", id);
    }

    @Override
    public List<String> getUserPermissions(Long userId) {
        return userMapper.selectPermissionsByUserId(userId);
    }

    @Override
    public boolean checkPermission(Long userId, String permissionCode) {
        List<String> permissions = getUserPermissions(userId);
        return permissions.contains(permissionCode);
    }

    /**
     * 转换实体为VO
     */
    private PermissionVO convertToVO(PermissionEntity entity) {
        PermissionVO vo = new PermissionVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
