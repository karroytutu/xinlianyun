package com.fmc.erp.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API网关服务启动类
 * <p>
 * 作为ERP系统的统一入口，提供路由转发、鉴权认证、限流熔断等功能。
 * 基于Spring Cloud Gateway（WebFlux）构建，不依赖Spring MVC。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
