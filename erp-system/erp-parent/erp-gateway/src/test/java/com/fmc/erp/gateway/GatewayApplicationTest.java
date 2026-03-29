package com.fmc.erp.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 网关服务启动测试类
 * <p>
 * 验证网关服务能否正常启动和加载上下文。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@SpringBootTest
class GatewayApplicationTest {

    /**
     * 测试上下文加载
     * <p>
     * 验证Spring Boot应用上下文能否正常加载，
     * 包括所有配置类和Bean的正确初始化。
     * </p>
     */
    @Test
    void contextLoads() {
        // 如果上下文加载失败，测试会自动失败
    }
}
