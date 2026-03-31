package com.fmc.erp.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * C端应用JWT配置
 * <p>
 * C端Token与B端Token使用不同的密钥和claim结构
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "erp.app.jwt")
public class AppJwtConfig {

    /**
     * JWT签名密钥
     * 必须与网关AppAuthGlobalFilter中使用的密钥一致
     */
    private String secret = "fmc-erp-app-jwt-secret-key-2024-32bytes-long";

    /**
     * AccessToken有效期（秒）
     * 默认2小时
     */
    private Long accessTokenExpire = 7200L;

    /**
     * RefreshToken有效期（秒）
     * 默认7天
     */
    private Long refreshTokenExpire = 604800L;

    /**
     * Token发行人
     */
    private String issuer = "FMC-ERP-APP";
}
