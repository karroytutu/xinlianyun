package com.fmc.erp.crm.dto.app;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * C端客户信息更新DTO
 * <p>
 * 客户只能修改部分字段：phone, email, avatar, contactName
 * 不能修改信用额度等敏感字段
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppUpdateProfileDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 联系电话
     */
    @Size(max = 20, message = "联系电话不能超过20个字符")
    private String phone;

    /**
     * 邮箱
     */
    @Size(max = 100, message = "邮箱不能超过100个字符")
    private String email;

    /**
     * 头像URL
     */
    @Size(max = 500, message = "头像URL不能超过500个字符")
    private String avatar;

    /**
     * 联系人姓名
     */
    @Size(max = 50, message = "联系人姓名不能超过50个字符")
    private String contactName;
}
