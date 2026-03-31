package com.fmc.erp.system.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class UserQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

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
     * 状态
     */
    private Integer status;

    /**
     * 组织ID
     */
    private Long orgId;

    /**
     * 页码
     */
    private Integer page;

    /**
     * 每页大小
     */
    private Integer size;
}
