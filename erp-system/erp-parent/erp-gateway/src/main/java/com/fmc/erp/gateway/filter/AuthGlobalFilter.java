package com.fmc.erp.gateway.filter;

import com.fmc.erp.gateway.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

/**
 * 全局鉴权过滤器
 * <p>
 * 对所有请求进行JWT Token验证，排除白名单路径。
 * 验证通过后将userId和username添加到请求头传递给下游服务。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * 白名单路径列表（不需要鉴权）
     */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/system-svc/auth/login",
            "/system-svc/auth/register",
            "/**/actuator/health",
            "/system-svc/captcha/**"
    );

    /**
     * 认证失败错误码
     */
    private static final int AUTH_FAILED_CODE = 100003;
    private static final String AUTH_FAILED_MESSAGE = "认证失败";

    /**
     * C端路径前缀，由 AppAuthGlobalFilter 处理
     */
    private static final String APP_PATH_PREFIX = "/app/";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        String method = request.getMethod().name();

        log.debug("鉴权过滤器处理请求: {} {}", method, path);

        // 跳过C端请求，由 AppAuthGlobalFilter 处理
        if (path.startsWith(APP_PATH_PREFIX)) {
            log.debug("C端请求，跳过B端鉴权: {}", path);
            return chain.filter(exchange);
        }

        // 检查是否在白名单中
        if (isWhiteList(path)) {
            log.debug("路径在白名单中，跳过鉴权: {}", path);
            return chain.filter(exchange);
        }

        // 获取Authorization请求头
        String authHeader = request.getHeaders().getFirst("Authorization");
        
        // 检查Token是否存在
        if (!StringUtils.hasText(authHeader)) {
            log.warn("请求缺少Authorization头: {}", path);
            return unauthorizedResponse(exchange.getResponse(), "缺少认证信息");
        }

        // 检查Token格式（Bearer token）
        if (!authHeader.startsWith("Bearer ")) {
            log.warn("Authorization头格式错误: {}", path);
            return unauthorizedResponse(exchange.getResponse(), "认证信息格式错误");
        }

        // 提取Token
        String token = authHeader.substring(7);
        
        if (!StringUtils.hasText(token)) {
            log.warn("Token为空: {}", path);
            return unauthorizedResponse(exchange.getResponse(), "认证信息为空");
        }

        // 验证Token
        if (!jwtUtil.validateToken(token)) {
            log.warn("Token验证失败: {}", path);
            return unauthorizedResponse(exchange.getResponse(), AUTH_FAILED_MESSAGE);
        }

        // 检查Token是否过期
        if (jwtUtil.isTokenExpired(token)) {
            log.warn("Token已过期: {}", path);
            return unauthorizedResponse(exchange.getResponse(), "登录已过期，请重新登录");
        }

        // 解析Token获取用户信息
        Long userId = jwtUtil.getUserId(token);
        String username = jwtUtil.getUsername(token);

        if (userId == null || !StringUtils.hasText(username)) {
            log.warn("Token中缺少用户信息: {}", path);
            return unauthorizedResponse(exchange.getResponse(), AUTH_FAILED_MESSAGE);
        }

        log.debug("Token验证通过: userId={}, username={}, path={}", userId, username, path);

        // 将用户信息添加到请求头，传递给下游服务
        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-User-Id", String.valueOf(userId))
                .header("X-Username", username)
                .build();

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build();

        return chain.filter(mutatedExchange);
    }

    /**
     * 检查路径是否在白名单中
     *
     * @param path 请求路径
     * @return true-在白名单中，false-不在白名单中
     */
    private boolean isWhiteList(String path) {
        for (String pattern : WHITE_LIST) {
            if (pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 返回401未认证响应
     *
     * @param response ServerHttpResponse
     * @param message  错误消息
     * @return Mono<Void>
     */
    private Mono<Void> unauthorizedResponse(ServerHttpResponse response, String message) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String responseBody = String.format(
                "{\"code\":%d,\"message\":\"%s\",\"data\":null,\"timestamp\":\"%s\"}",
                AUTH_FAILED_CODE, message, Instant.now().toString()
        );

        DataBuffer buffer = response.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        // 优先级较高，在日志过滤器之后执行
        return -100;
    }
}
