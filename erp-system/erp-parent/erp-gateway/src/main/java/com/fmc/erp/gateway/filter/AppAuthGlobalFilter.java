package com.fmc.erp.gateway.filter;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;

/**
 * C端全局鉴权过滤器
 * <p>
 * 仅处理 /app/** 路径的请求，使用C端独立JWT密钥进行验证。
 * 验证通过后将 customerId 和 openid 传递给下游服务。
 * 与B端 AuthGlobalFilter 互不干扰。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class AppAuthGlobalFilter implements GlobalFilter, Ordered {

    /**
     * C端路径前缀
     */
    private static final String APP_PATH_PREFIX = "/app/";

    /**
     * C端JWT密钥（与B端使用不同的密钥）
     */
    @Value("${erp.app.jwt.secret:fmc-erp-app-jwt-secret-key-2024-32bytes-long}")
    private String appJwtSecret;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * C端白名单路径列表（无需鉴权）
     * - /app/auth/wx-login: 微信登录
     * - /app/categories: 分类列表（GET）
     * - /app/products: 商品列表（GET）
     * - /app/products/{id}: 商品详情（GET）
     * - /app/banners: 首页Banner（GET）
     * - /app/products/recommend: 推荐商品（GET）
     */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/app/auth/wx-login",
            "/app/auth/refresh",
            "/app/categories",
            "/app/categories/**",
            "/app/products",
            "/app/products/**",
            "/app/banners",
            "/app/banners/**",
            "/**/actuator/health"
    );

    /**
     * 认证失败错误码（C端）
     */
    private static final int AUTH_FAILED_CODE = 110002;
    private static final String AUTH_FAILED_MESSAGE = "Token无效或已过期";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        String method = request.getMethod().name();

        // 只处理 /app/** 路径
        if (!path.startsWith(APP_PATH_PREFIX)) {
            return chain.filter(exchange);
        }

        log.debug("C端鉴权过滤器处理请求: {} {}", method, path);

        // 白名单：GET方法的公开接口无需鉴权
        if (isPublicPath(path, request.getMethod())) {
            log.debug("C端路径在白名单中，跳过鉴权: {} {}", method, path);
            return chain.filter(exchange);
        }

        // 获取Authorization请求头
        String authHeader = request.getHeaders().getFirst("Authorization");

        if (!StringUtils.hasText(authHeader)) {
            log.warn("C端请求缺少Authorization头: {}", path);
            return unauthorizedResponse(exchange.getResponse(), "缺少认证信息");
        }

        if (!authHeader.startsWith("Bearer ")) {
            log.warn("C端Authorization头格式错误: {}", path);
            return unauthorizedResponse(exchange.getResponse(), "认证信息格式错误");
        }

        String token = authHeader.substring(7);

        if (!StringUtils.hasText(token)) {
            log.warn("C端Token为空: {}", path);
            return unauthorizedResponse(exchange.getResponse(), "认证信息为空");
        }

        // 验证C端Token
        Claims claims;
        try {
            claims = parseAppToken(token);
        } catch (ExpiredJwtException e) {
            log.warn("C端Token已过期: {}", path);
            return unauthorizedResponse(exchange.getResponse(), "登录已过期，请重新登录");
        } catch (JwtException e) {
            log.warn("C端Token验证失败: {}, error={}", path, e.getMessage());
            return unauthorizedResponse(exchange.getResponse(), AUTH_FAILED_MESSAGE);
        }

        // 校验Token类型（C端Token的type字段应为customer）
        String tokenType = (String) claims.get("type");
        if (!"customer".equals(tokenType)) {
            log.warn("C端Token类型错误: type={}, path={}", tokenType, path);
            return unauthorizedResponse(exchange.getResponse(), AUTH_FAILED_MESSAGE);
        }

        // 校验Token是否过期
        Date expiration = claims.getExpiration();
        if (expiration != null && expiration.before(new Date())) {
            log.warn("C端Token已过期: {}", path);
            return unauthorizedResponse(exchange.getResponse(), "登录已过期，请重新登录");
        }

        // 从Token中提取 customerId（存储在 sub 字段）和 openid
        String customerIdStr = claims.getSubject();
        String openid = (String) claims.get("openid");

        if (!StringUtils.hasText(customerIdStr)) {
            log.warn("C端Token中缺少customerId: {}", path);
            return unauthorizedResponse(exchange.getResponse(), AUTH_FAILED_MESSAGE);
        }

        log.debug("C端Token验证通过: customerId={}, path={}", customerIdStr, path);

        // 将客户信息通过Header传递给下游服务
        ServerHttpRequest.Builder mutatedRequestBuilder = request.mutate()
                .header("X-Customer-Id", customerIdStr);

        if (StringUtils.hasText(openid)) {
            mutatedRequestBuilder.header("X-Customer-Openid", openid);
        }

        ServerHttpRequest mutatedRequest = mutatedRequestBuilder.build();
        ServerWebExchange mutatedExchange = exchange.mutate().request(mutatedRequest).build();

        return chain.filter(mutatedExchange);
    }

    /**
     * 判断是否为公开路径（白名单），只有GET请求的白名单路径才免鉴权
     *
     * @param path   请求路径
     * @param method HTTP方法
     * @return true-无需鉴权
     */
    private boolean isPublicPath(String path, HttpMethod method) {
        // /app/auth/wx-login 不限HTTP方法
        if ("/app/auth/wx-login".equals(path) || "/app/auth/refresh".equals(path)) {
            return true;
        }

        // 其他白名单路径仅GET免鉴权
        if (HttpMethod.GET.equals(method)) {
            for (String pattern : WHITE_LIST) {
                if (pathMatcher.match(pattern, path)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * 解析C端JWT Token
     *
     * @param token Token字符串
     * @return Claims
     * @throws JwtException Token无效时抛出
     */
    private Claims parseAppToken(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(getAppSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 获取C端JWT签名密钥
     *
     * @return SecretKey
     */
    private SecretKey getAppSigningKey() {
        String key = StringUtils.hasText(appJwtSecret) ? appJwtSecret
                : "fmc-erp-app-jwt-secret-key-2024-32bytes-long";
        if (key.length() < 32) {
            key = String.format("%-32s", key).replace(' ', '0');
        }
        byte[] keyBytes = Base64.getEncoder().encode(key.getBytes(StandardCharsets.UTF_8));
        return Keys.hmacShaKeyFor(keyBytes);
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
        // 优先级高于B端 AuthGlobalFilter（-100），确保C端请求先被本过滤器处理
        return -200;
    }
}
