package com.fmc.erp.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类
 * <p>
 * 基础WebMvc配置，可在此扩展：
 * - 跨域配置
 * - 拦截器配置
 * - 消息转换器配置
 * - 视图解析器配置
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    // 后续可在此添加：
    // - CORS跨域配置
    // - 拦截器注册
    // - 参数解析器
    // - 返回值处理器
}
