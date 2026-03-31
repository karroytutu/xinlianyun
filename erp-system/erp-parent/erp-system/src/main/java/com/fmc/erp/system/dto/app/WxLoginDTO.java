package com.fmc.erp.system.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 微信小程序登录DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class WxLoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 微信登录code（wx.login()返回）
     */
    @NotBlank(message = "微信登录code不能为空")
    private String code;

    /**
     * 加密的用户数据（可选，用于获取手机号）
     */
    private String encryptedData;

    /**
     * 加密算法初始向量（可选）
     */
    private String iv;
}
