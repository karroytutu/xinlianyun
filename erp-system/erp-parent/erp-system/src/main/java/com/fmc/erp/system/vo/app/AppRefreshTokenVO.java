package com.fmc.erp.system.vo.app;

import lombok.Data;

import java.io.Serializable;

/**
 * 刷新Token响应VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppRefreshTokenVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 访问令牌
     */
    private String token;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 过期时间（秒）
     */
    private Long expiresIn;
}
