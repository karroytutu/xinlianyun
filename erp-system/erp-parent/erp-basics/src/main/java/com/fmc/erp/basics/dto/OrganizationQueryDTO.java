package com.fmc.erp.basics.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 组织查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrganizationQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 组织名称（模糊查询）
     */
    private String orgName;

    /**
     * 组织类型：1-公司 2-部门 3-小组
     */
    private Integer orgType;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 父组织ID
     */
    private Long parentId;
}
