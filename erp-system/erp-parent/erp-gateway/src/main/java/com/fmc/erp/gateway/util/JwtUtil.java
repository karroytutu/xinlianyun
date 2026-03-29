package com.fmc.erp.gateway.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

/**
 * JWT工具类（网关独立版）
 * <p>
 * 基于JJWT库实现Token的解析和验证。
 * 此版本为网关服务专用，仅包含解析和验证功能（不包含生成Token功能）。
 * 密钥和算法与erp-common中的JwtUtil保持一致，确保Token互通。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class JwtUtil {

    /**
     * 默认密钥（与erp-common中的JwtUtil保持一致）
     * 仅用于开发环境，生产环境请通过配置注入
     */
    private static final String DEFAULT_SECRET = "erp-system-jwt-secret-key-must-be-at-least-256-bits-long-for-hs256";

    /**
     * JWT密钥
     */
    @Value("${erp.jwt.secret:erp-system-jwt-secret-key-must-be-at-least-256-bits-long-for-hs256}")
    private String secret;

    /**
     * 获取签名密钥
     * <p>
     * 确保密钥长度至少256位（32字节），使用Base64编码。
     * 与erp-common中的实现保持一致。
     * </p>
     *
     * @return SecretKey
     */
    private SecretKey getSigningKey() {
        String key = (secret != null && !secret.isEmpty()) ? secret : DEFAULT_SECRET;
        // 确保密钥长度至少256位（32字节）
        if (key.length() < 32) {
            key = String.format("%-32s", key).replace(' ', '0');
        }
        // 使用Base64编码密钥
        byte[] keyBytes = Base64.getEncoder().encode(key.getBytes(StandardCharsets.UTF_8));
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 解析Token
     *
     * @param token Token字符串
     * @return Claims对象
     * @throws JwtException Token解析异常
     */
    public Claims parseToken(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从Token中获取用户ID
     *
     * @param token Token字符串
     * @return 用户ID
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        Object userId = claims.get("userId");
        if (userId instanceof Number) {
            return ((Number) userId).longValue();
        }
        return null;
    }

    /**
     * 从Token中获取用户名
     *
     * @param token Token字符串
     * @return 用户名
     */
    public String getUsername(String token) {
        Claims claims = parseToken(token);
        return (String) claims.get("username");
    }

    /**
     * 判断Token是否过期
     *
     * @param token Token字符串
     * @return true-已过期或无效，false-未过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            log.debug("Token已过期");
            return true;
        } catch (JwtException e) {
            log.debug("Token验证失败: {}", e.getMessage());
            return true;
        }
    }

    /**
     * 验证Token是否有效
     *
     * @param token Token字符串
     * @return true-有效，false-无效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.debug("Token已过期");
            return false;
        } catch (UnsupportedJwtException e) {
            log.debug("不支持的Token格式");
            return false;
        } catch (MalformedJwtException e) {
            log.debug("Token格式错误");
            return false;
        } catch (SecurityException e) {
            log.debug("Token签名验证失败");
            return false;
        } catch (JwtException e) {
            log.debug("Token验证失败: {}", e.getMessage());
            return false;
        }
    }
}
