package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 组织机构实体
 * <p>
 * 对应数据库表：mst_organization
 * 用于管理公司的组织架构，支持多级树形结构
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_organization")
public class OrganizationEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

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
     * 父级路径（如：/1/2/3）
     */
    private String parentPath;

    /**
     * 层级深度
     */
    private Integer level;

    /**
     * 负责人ID
     */
    private Long leaderId;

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
}
