package com.fmc.erp.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

/**
 * 跨域配置类
 * <p>
 * 配置全局跨域规则，允许前端应用跨域访问API。
 * 基于WebFlux的CorsWebFilter实现。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Configuration
public class CorsConfig {

    /**
     * 配置CORS过滤器
     * <p>
     * 允许所有来源、所有方法、所有请求头，支持携带凭证。
     * 预检请求缓存时间为1小时（3600秒）。
     * </p>
     *
     * @return CorsWebFilter
     */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许所有来源（生产环境建议配置具体域名）
        config.addAllowedOriginPattern("*");
        // 允许所有HTTP方法
        config.addAllowedMethod("*");
        // 允许所有请求头
        config.addAllowedHeader("*");
        // 允许携带凭证（Cookie等）
        config.setAllowCredentials(true);
        // 预检请求缓存时间（秒）
        config.setMaxAge(3600L);
        // 暴露的响应头
        config.addExposedHeader("Authorization");
        config.addExposedHeader("X-Request-Id");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有路径应用CORS配置
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
}
