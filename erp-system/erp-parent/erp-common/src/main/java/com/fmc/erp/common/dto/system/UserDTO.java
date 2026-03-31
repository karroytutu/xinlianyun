package com.fmc.erp.common.dto.system;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户信息DTO
 * <p>
 * 用于服务间传递用户基本信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class UserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 组织ID
     */
    private Long orgId;

    /**
     * 组织名称
     */
    private String orgName;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;
}
