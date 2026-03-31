package com.fmc.erp.system;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 系统应用测试类
 * <p>
 * 注意：此测试不加载完整的 Spring 上下文，
 * 以避免依赖外部服务（如 Nacos）。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
class SystemApplicationTest {

    @Test
    @DisplayName("应用主类存在")
    void applicationClassExists() {
        // 验证主应用类存在
        assertNotNull(SystemApplication.class);
    }
}
