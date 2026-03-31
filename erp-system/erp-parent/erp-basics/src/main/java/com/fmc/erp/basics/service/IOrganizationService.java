package com.fmc.erp.basics.service;

import com.fmc.erp.basics.dto.OrganizationCreateDTO;
import com.fmc.erp.basics.dto.OrganizationUpdateDTO;
import com.fmc.erp.basics.vo.OrganizationTreeVO;
import com.fmc.erp.basics.vo.OrganizationVO;

import java.util.List;

/**
 * 组织机构服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IOrganizationService {

    /**
     * 获取组织树
     *
     * @return 组织树列表
     */
    List<OrganizationTreeVO> getOrganizationTree();

    /**
     * 根据父组织ID获取子组织树
     *
     * @param parentId 父组织ID
     * @return 子组织树列表
     */
    List<OrganizationTreeVO> getChildrenByParentId(Long parentId);

    /**
     * 根据ID获取组织详情
     *
     * @param id 组织ID
     * @return 组织VO
     */
    OrganizationVO getOrganizationById(Long id);

    /**
     * 创建组织
     *
     * @param dto 组织创建DTO
     * @return 组织VO
     */
    OrganizationVO createOrganization(OrganizationCreateDTO dto);

    /**
     * 更新组织
     *
     * @param dto 组织更新DTO
     * @return 组织VO
     */
    OrganizationVO updateOrganization(OrganizationUpdateDTO dto);

    /**
     * 删除组织
     *
     * @param id 组织ID
     */
    void deleteOrganization(Long id);

    /**
     * 切换组织状态
     *
     * @param id     组织ID
     * @param status 状态：1-启用 0-禁用
     */
    void toggleStatus(Long id, Integer status);
}
