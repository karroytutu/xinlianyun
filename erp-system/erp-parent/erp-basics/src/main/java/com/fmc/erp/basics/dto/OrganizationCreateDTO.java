package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 组织创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OrganizationCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 组织编码
     */
    @NotBlank(message = "组织编码不能为空")
    @Size(max = 50, message = "组织编码不能超过50个字符")
    private String orgCode;

    /**
     * 组织名称
     */
    @NotBlank(message = "组织名称不能为空")
    @Size(max = 100, message = "组织名称不能超过100个字符")
    private String orgName;

    /**
     * 组织类型：1-公司 2-部门 3-小组
     */
    private Integer orgType = 1;

    /**
     * 父组织ID
     */
    private Long parentId;

    /**
     * 负责人姓名
     */
    @Size(max = 50, message = "负责人姓名不能超过50个字符")
    private String leaderName;

    /**
     * 联系电话
     */
    @Size(max = 20, message = "联系电话不能超过20个字符")
    private String phone;

    /**
     * 邮箱
     */
    @Size(max = 100, message = "邮箱不能超过100个字符")
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
