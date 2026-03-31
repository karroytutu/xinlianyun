package com.fmc.erp.system.vo.app;

import lombok.Data;

import java.io.Serializable;

/**
 * 客户信息VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CustomerInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    private Long id;

    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 状态：1-潜在 2-正式 3-暂停
     */
    private Integer status;

    /**
     * 是否首次登录
     */
    private Boolean isFirstLogin;
}
