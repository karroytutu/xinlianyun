package com.fmc.erp.gateway.config;

import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.BlockRequestHandler;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.GatewayCallbackManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import jakarta.annotation.PostConstruct;

/**
 * Sentinel限流熔断配置类
 * <p>
 * 配置Sentinel的限流熔断处理逻辑，当请求被限流时返回统一的JSON响应。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Configuration
public class SentinelConfig {

    /**
     * 初始化Sentinel配置
     * <p>
     * 设置自定义的限流处理逻辑，返回统一的JSON格式错误响应。
     * 错误码：100007（请求过于频繁）
     * </p>
     */
    @PostConstruct
    public void init() {
        BlockRequestHandler blockRequestHandler = new BlockRequestHandler() {
            @Override
            public Mono<ServerResponse> handleRequest(ServerWebExchange exchange, Throwable ex) {
                log.warn("请求被限流: {}", exchange.getRequest().getPath());
                
                // 构建限流响应JSON
                String responseBody = "{\"code\":100007,\"message\":\"请求过于频繁\",\"data\":null,\"timestamp\":\"" 
                        + java.time.Instant.now().toString() + "\"}";
                
                return ServerResponse.status(HttpStatus.TOO_MANY_REQUESTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(responseBody);
            }
        };
        
        GatewayCallbackManager.setBlockHandler(blockRequestHandler);
        log.info("Sentinel限流处理器配置完成");
    }
}
