package com.fmc.erp.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 联系人创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ContactCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    /**
     * 联系人姓名
     */
    @NotBlank(message = "联系人姓名不能为空")
    @Size(max = 50, message = "联系人姓名不能超过50个字符")
    private String contactName;

    /**
     * 职位
     */
    @Size(max = 50, message = "职位不能超过50个字符")
    private String position;

    /**
     * 联系电话
     */
    @Size(max = 20, message = "联系电话不能超过20个字符")
    private String phone;

    /**
     * 手机号
     */
    @Size(max = 20, message = "手机号不能超过20个字符")
    private String mobile;

    /**
     * 邮箱
     */
    @Size(max = 100, message = "邮箱不能超过100个字符")
    private String email;

    /**
     * 微信号
     */
    @Size(max = 50, message = "微信号不能超过50个字符")
    private String wechat;

    /**
     * 是否默认联系人：0-否 1-是
     */
    private Integer isDefault;

    /**
     * 是否决策人：0-否 1-是
     */
    private Integer isDecisionMaker;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
