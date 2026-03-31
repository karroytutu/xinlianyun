package com.fmc.erp.basics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fmc.erp.basics.constant.BasicsErrorCode;
import com.fmc.erp.basics.dto.OrganizationCreateDTO;
import com.fmc.erp.basics.dto.OrganizationUpdateDTO;
import com.fmc.erp.basics.entity.OrganizationEntity;
import com.fmc.erp.basics.mapper.OrganizationMapper;
import com.fmc.erp.basics.service.IOrganizationService;
import com.fmc.erp.basics.vo.OrganizationTreeVO;
import com.fmc.erp.basics.vo.OrganizationVO;
import com.fmc.erp.common.exception.BizException;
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
 * 组织机构服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationServiceImpl implements IOrganizationService {

    private final OrganizationMapper organizationMapper;

    @Override
    public List<OrganizationTreeVO> getOrganizationTree() {
        LambdaQueryWrapper<OrganizationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(OrganizationEntity::getSortOrder);
        List<OrganizationEntity> allOrgs = organizationMapper.selectList(wrapper);
        if (allOrgs.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, List<OrganizationEntity>> parentMap = allOrgs.stream()
                .collect(Collectors.groupingBy(org -> org.getParentId() != null ? org.getParentId() : 0L));
        return buildOrgTree(parentMap, 0L);
    }

    @Override
    public List<OrganizationTreeVO> getChildrenByParentId(Long parentId) {
        LambdaQueryWrapper<OrganizationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrganizationEntity::getParentId, parentId)
                .orderByAsc(OrganizationEntity::getSortOrder);
        List<OrganizationEntity> children = organizationMapper.selectList(wrapper);
        if (children.isEmpty()) {
            return new ArrayList<>();
        }
        // 获取所有子树需要的记录
        LambdaQueryWrapper<OrganizationEntity> allWrapper = new LambdaQueryWrapper<>();
        allWrapper.orderByAsc(OrganizationEntity::getSortOrder);
        List<OrganizationEntity> allOrgs = organizationMapper.selectList(allWrapper);
        Map<Long, List<OrganizationEntity>> parentMap = allOrgs.stream()
                .collect(Collectors.groupingBy(org -> org.getParentId() != null ? org.getParentId() : 0L));
        return buildOrgTree(parentMap, parentId);
    }

    @Override
    public OrganizationVO getOrganizationById(Long id) {
        OrganizationEntity entity = organizationMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.ORG_NOT_FOUND, BasicsErrorCode.MSG_ORG_NOT_FOUND);
        }
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrganizationVO createOrganization(OrganizationCreateDTO dto) {
        // 1. 校验orgCode唯一
        LambdaQueryWrapper<OrganizationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrganizationEntity::getOrgCode, dto.getOrgCode());
        if (organizationMapper.selectCount(wrapper) > 0) {
            throw new BizException(BasicsErrorCode.ORG_CODE_EXISTS, BasicsErrorCode.MSG_ORG_CODE_EXISTS);
        }

        // 2. 如果指定了parentId，校验父组织存在
        String parentPath = "/";
        Integer level = 1;
        if (dto.getParentId() != null && dto.getParentId() > 0) {
            OrganizationEntity parent = organizationMapper.selectById(dto.getParentId());
            if (parent == null) {
                throw new BizException(BasicsErrorCode.ORG_NOT_FOUND, BasicsErrorCode.MSG_ORG_NOT_FOUND);
            }
            parentPath = parent.getParentPath() + dto.getParentId() + "/";
            level = parent.getLevel() + 1;
        }

        // 3. 创建实体
        OrganizationEntity entity = new OrganizationEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setParentPath(parentPath);
        entity.setLevel(level);
        entity.setStatus(1);

        organizationMapper.insert(entity);
        log.info("创建组织成功: orgCode={}, orgName={}", dto.getOrgCode(), dto.getOrgName());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrganizationVO updateOrganization(OrganizationUpdateDTO dto) {
        // 1. 校验组织存在
        OrganizationEntity entity = organizationMapper.selectById(dto.getId());
        if (entity == null) {
            throw new BizException(BasicsErrorCode.ORG_NOT_FOUND, BasicsErrorCode.MSG_ORG_NOT_FOUND);
        }

        // 2. 逐字段更新（参考MenuServiceImpl模式）
        if (dto.getOrgName() != null) {
            entity.setOrgName(dto.getOrgName());
        }
        if (dto.getOrgType() != null) {
            entity.setOrgType(dto.getOrgType());
        }
        if (dto.getLeaderName() != null) {
            entity.setLeaderName(dto.getLeaderName());
        }
        if (dto.getPhone() != null) {
            entity.setPhone(dto.getPhone());
        }
        if (dto.getEmail() != null) {
            entity.setEmail(dto.getEmail());
        }
        if (dto.getSortOrder() != null) {
            entity.setSortOrder(dto.getSortOrder());
        }
        if (dto.getRemark() != null) {
            entity.setRemark(dto.getRemark());
        }

        organizationMapper.updateById(entity);
        log.info("更新组织成功: id={}", dto.getId());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrganization(Long id) {
        // 1. 校验组织存在
        OrganizationEntity entity = organizationMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.ORG_NOT_FOUND, BasicsErrorCode.MSG_ORG_NOT_FOUND);
        }

        // 2. 校验没有子组织
        LambdaQueryWrapper<OrganizationEntity> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(OrganizationEntity::getParentId, id);
        if (organizationMapper.selectCount(childWrapper) > 0) {
            throw new BizException(BasicsErrorCode.ORG_HAS_CHILDREN, BasicsErrorCode.MSG_ORG_HAS_CHILDREN);
        }

        organizationMapper.deleteById(id);
        log.info("删除组织成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        // 1. 校验组织存在
        OrganizationEntity entity = organizationMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.ORG_NOT_FOUND, BasicsErrorCode.MSG_ORG_NOT_FOUND);
        }

        // 2. 更新状态
        entity.setStatus(status);
        organizationMapper.updateById(entity);
        log.info("切换组织状态成功: id={}, status={}", id, status);
    }

    /**
     * 递归构建组织树
     */
    private List<OrganizationTreeVO> buildOrgTree(Map<Long, List<OrganizationEntity>> parentMap, Long parentId) {
        List<OrganizationEntity> children = parentMap.get(parentId);
        if (children == null || children.isEmpty()) {
            return new ArrayList<>();
        }
        return children.stream().map(org -> {
            OrganizationTreeVO vo = new OrganizationTreeVO();
            BeanUtils.copyProperties(org, vo);
            vo.setChildren(buildOrgTree(parentMap, org.getId()));
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 转换为VO
     */
    private OrganizationVO convertToVO(OrganizationEntity entity) {
        OrganizationVO vo = new OrganizationVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
