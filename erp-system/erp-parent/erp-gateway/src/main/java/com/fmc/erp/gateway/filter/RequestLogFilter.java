package com.fmc.erp.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.util.UUID;

/**
 * 请求日志过滤器
 * <p>
 * 记录所有请求的详细信息，包括请求ID、方法、路径、客户端IP、响应状态码和请求耗时。
 * 便于问题排查和性能监控。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class RequestLogFilter implements GlobalFilter, Ordered {

    /**
     * 请求ID请求头名称
     */
    private static final String REQUEST_ID_HEADER = "X-Request-Id";

    /**
     * 请求开始时间属性名
     */
    private static final String START_TIME_ATTR = "startTime";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // 生成或获取请求ID
        String requestId = request.getHeaders().getFirst(REQUEST_ID_HEADER);
        if (requestId == null || requestId.isEmpty()) {
            requestId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        }
        
        // 获取请求信息
        final String method = request.getMethod().name();
        final String path = request.getPath().value();
        final String finalRequestId = requestId;
        String clientIp = getClientIp(request);
        
        // 记录请求开始时间
        long startTime = System.currentTimeMillis();
        exchange.getAttributes().put(START_TIME_ATTR, startTime);
        
        // 将请求ID添加到请求头，传递给下游服务
        ServerHttpRequest mutatedRequest = request.mutate()
                .header(REQUEST_ID_HEADER, finalRequestId)
                .build();
        
        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build();

        log.info("[{}] {} {} - ClientIP: {} - Start", finalRequestId, method, path, clientIp);

        return chain.filter(mutatedExchange).doFinally(signalType -> {
            // 计算请求耗时
            long endTime = System.currentTimeMillis();
            Long start = exchange.getAttribute(START_TIME_ATTR);
            long duration = start != null ? (endTime - start) : 0;
            
            // 获取响应状态码
            ServerHttpResponse response = exchange.getResponse();
            int statusCode = response.getStatusCode() != null ? 
                    response.getStatusCode().value() : 0;
            
            log.info("[{}] {} {} -> {} ({}ms)", finalRequestId, method, path, statusCode, duration);
        });
    }

    /**
     * 获取客户端真实IP地址
     * <p>
     * 优先从X-Forwarded-For、X-Real-IP等代理头中获取，
     * 如果没有则使用直接连接的IP地址。
     * </p>
     *
     * @param request ServerHttpRequest
     * @return 客户端IP地址
     */
    private String getClientIp(ServerHttpRequest request) {
        // 尝试从代理头中获取真实IP
        String ip = request.getHeaders().getFirst("X-Forwarded-For");
        
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeaders().getFirst("X-Real-IP");
        }
        
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeaders().getFirst("Proxy-Client-IP");
        }
        
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeaders().getFirst("WL-Proxy-Client-IP");
        }
        
        // 如果都没有，使用直接连接的地址
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            InetSocketAddress remoteAddress = request.getRemoteAddress();
            if (remoteAddress != null) {
                ip = remoteAddress.getAddress().getHostAddress();
            }
        }
        
        // 处理多个IP的情况（X-Forwarded-For可能包含多个IP）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip != null ? ip : "unknown";
    }

    @Override
    public int getOrder() {
        // 最高优先级，最先执行
        return -200;
    }
}
