package com.fmc.erp.system.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 刷新Token请求DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class RefreshTokenDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 刷新令牌
     */
    @NotBlank(message = "refreshToken不能为空")
    private String refreshToken;
}
