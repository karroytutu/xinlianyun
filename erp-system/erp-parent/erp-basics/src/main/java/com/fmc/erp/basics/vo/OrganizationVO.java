package com.fmc.erp.basics.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 组织VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OrganizationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 组织ID
     */
    private Long id;

    /**
     * 组织编码
     */
    private String orgCode;

    /**
     * 组织名称
     */
    private String orgName;

    /**
     * 组织类型：1-公司 2-部门 3-小组
     */
    private Integer orgType;

    /**
     * 父组织ID
     */
    private Long parentId;

    /**
     * 父组织路径
     */
    private String parentPath;

    /**
     * 层级
     */
    private Integer level;

    /**
     * 负责人姓名
     */
    private String leaderName;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
