package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 组织信息DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OrganizationDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 组织ID */
    private Long id;

    /** 组织编码 */
    private String orgCode;

    /** 组织名称 */
    private String orgName;

    /** 组织类型：1-公司 2-部门 3-小组 */
    private Integer orgType;

    /** 父组织ID */
    private Long parentId;

    /** 父级路径 */
    private String parentPath;

    /** 层级深度 */
    private Integer level;

    /** 负责人姓名 */
    private String leaderName;

    /** 联系电话 */
    private String phone;

    /** 状态：1-启用 0-禁用 */
    private Integer status;

    /** 子组织列表 */
    private List<OrganizationDTO> children;
}
