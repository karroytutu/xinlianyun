package com.fmc.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.system.constant.SystemErrorCode;
import com.fmc.erp.system.dto.MenuCreateDTO;
import com.fmc.erp.system.dto.MenuUpdateDTO;
import com.fmc.erp.system.entity.MenuEntity;
import com.fmc.erp.system.mapper.MenuMapper;
import com.fmc.erp.system.service.IMenuService;
import com.fmc.erp.system.vo.MenuTreeVO;
import com.fmc.erp.system.vo.MenuVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜单服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements IMenuService {

    private final MenuMapper menuMapper;

    @Override
    public List<MenuTreeVO> getMenuTree() {
        // 查询所有有效菜单
        LambdaQueryWrapper<MenuEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MenuEntity::getIsDeleted, 0)
                .eq(MenuEntity::getStatus, 1)
                .orderByAsc(MenuEntity::getSortOrder);
        List<MenuEntity> allMenus = menuMapper.selectList(wrapper);

        if (allMenus.isEmpty()) {
            return new ArrayList<>();
        }

        // 按 parentId 分组
        Map<Long, List<MenuEntity>> parentMap = allMenus.stream()
                .collect(Collectors.groupingBy(m -> m.getParentId() != null ? m.getParentId() : 0L));

        // 构建树形结构
        return buildMenuTree(parentMap, 0L);
    }

    @Override
    public List<MenuTreeVO> getUserMenuTree(Long userId) {
        // 查询用户有权限的菜单
        List<MenuEntity> userMenus = menuMapper.selectMenusByUserId(userId);

        if (userMenus.isEmpty()) {
            return new ArrayList<>();
        }

        // 按 parentId 分组
        Map<Long, List<MenuEntity>> parentMap = userMenus.stream()
                .collect(Collectors.groupingBy(m -> m.getParentId() != null ? m.getParentId() : 0L));

        // 构建树形结构
        return buildMenuTree(parentMap, 0L);
    }

    /**
     * 递归构建菜单树
     *
     * @param parentMap 按parentId分组的菜单Map
     * @param parentId  父ID
     * @return 菜单树列表
     */
    private List<MenuTreeVO> buildMenuTree(Map<Long, List<MenuEntity>> parentMap, Long parentId) {
        List<MenuEntity> children = parentMap.get(parentId);
        if (children == null || children.isEmpty()) {
            return new ArrayList<>();
        }

        // 按 sortOrder 排序
        children.sort(Comparator.comparing(MenuEntity::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder())));

        return children.stream()
                .map(entity -> {
                    MenuTreeVO treeVO = new MenuTreeVO();
                    BeanUtils.copyProperties(entity, treeVO);
                    // 递归构建子节点
                    treeVO.setChildren(buildMenuTree(parentMap, entity.getId()));
                    return treeVO;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MenuVO createMenu(MenuCreateDTO dto) {
        // 校验菜单编码唯一性
        LambdaQueryWrapper<MenuEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MenuEntity::getMenuCode, dto.getMenuCode())
                .eq(MenuEntity::getIsDeleted, 0);
        if (menuMapper.selectCount(wrapper) > 0) {
            throw new BizException(SystemErrorCode.MENU_CODE_EXISTS, SystemErrorCode.MSG_MENU_CODE_EXISTS);
        }

        // 创建菜单实体
        MenuEntity entity = new MenuEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1); // 默认启用
        entity.setVisible(dto.getVisible() != null ? dto.getVisible() : 1); // 默认可见
        entity.setIsExternal(dto.getIsExternal() != null ? dto.getIsExternal() : 0); // 默认非外链
        entity.setIsCached(dto.getIsCached() != null ? dto.getIsCached() : 1); // 默认缓存

        // 处理父ID：null 转为 0
        if (entity.getParentId() == null) {
            entity.setParentId(0L);
        }

        // 保存
        menuMapper.insert(entity);

        log.info("创建菜单成功: id={}, menuCode={}", entity.getId(), entity.getMenuCode());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MenuVO updateMenu(MenuUpdateDTO dto) {
        // 查询菜单
        MenuEntity entity = menuMapper.selectById(dto.getId());
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(SystemErrorCode.MENU_NOT_FOUND, SystemErrorCode.MSG_MENU_NOT_FOUND);
        }

        // 更新字段
        if (dto.getMenuName() != null) {
            entity.setMenuName(dto.getMenuName());
        }
        if (dto.getMenuType() != null) {
            entity.setMenuType(dto.getMenuType());
        }
        if (dto.getParentId() != null) {
            entity.setParentId(dto.getParentId());
        }
        if (dto.getPath() != null) {
            entity.setPath(dto.getPath());
        }
        if (dto.getComponent() != null) {
            entity.setComponent(dto.getComponent());
        }
        if (dto.getIcon() != null) {
            entity.setIcon(dto.getIcon());
        }
        if (dto.getPermissionCode() != null) {
            entity.setPermissionCode(dto.getPermissionCode());
        }
        if (dto.getSortOrder() != null) {
            entity.setSortOrder(dto.getSortOrder());
        }
        if (dto.getVisible() != null) {
            entity.setVisible(dto.getVisible());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        if (dto.getIsExternal() != null) {
            entity.setIsExternal(dto.getIsExternal());
        }
        if (dto.getIsCached() != null) {
            entity.setIsCached(dto.getIsCached());
        }

        // 保存
        menuMapper.updateById(entity);

        log.info("更新菜单成功: id={}", entity.getId());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMenu(Long id) {
        // 查询菜单
        MenuEntity entity = menuMapper.selectById(id);
        if (entity == null || entity.getIsDeleted() == 1) {
            throw new BizException(SystemErrorCode.MENU_NOT_FOUND, SystemErrorCode.MSG_MENU_NOT_FOUND);
        }

        // 检查是否有子菜单
        LambdaQueryWrapper<MenuEntity> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(MenuEntity::getParentId, id)
                .eq(MenuEntity::getIsDeleted, 0);
        if (menuMapper.selectCount(childWrapper) > 0) {
            throw new BizException(SystemErrorCode.MENU_HAS_CHILDREN, SystemErrorCode.MSG_MENU_HAS_CHILDREN);
        }

        // 软删除菜单
        menuMapper.deleteById(id);

        log.info("删除菜单成功: id={}", id);
    }

    /**
     * 转换实体为VO
     */
    private MenuVO convertToVO(MenuEntity entity) {
        MenuVO vo = new MenuVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
