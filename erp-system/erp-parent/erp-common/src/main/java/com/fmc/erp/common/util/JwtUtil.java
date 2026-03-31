package com.fmc.erp.common.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * <p>
 * 基于JJWT库实现Token的生成、解析和验证。
 * Token有效期默认为24小时。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class JwtUtil {

    /**
     * 默认密钥（仅用于开发环境，生产环境请通过配置注入）
     */
    private static final String DEFAULT_SECRET = "erp-system-jwt-secret-key-must-be-at-least-256-bits-long-for-hs256";

    /**
     * 默认Token有效期（24小时，单位：毫秒）
     */
    private static final long DEFAULT_EXPIRATION = 24 * 60 * 60 * 1000;

    /**
     * JWT密钥
     */
    @Value("${erp.jwt.secret:erp-system-jwt-secret-key-must-be-at-least-256-bits-long-for-hs256}")
    private String secret;

    /**
     * Token有效期（毫秒）
     */
    @Value("${erp.jwt.expiration:86400000}")
    private Long expiration;

    /**
     * Token发行人
     */
    @Value("${erp.jwt.issuer:FMC-ERP}")
    private String issuer;

    /**
     * 获取签名密钥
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
     * 生成JWT Token
     *
     * @param userId   用户ID
     * @param username 用户名
     * @return Token字符串
     */
    public String generateToken(Long userId, String username) {
        return generateToken(userId, username, new HashMap<>());
    }

    /**
     * 生成JWT Token（带额外声明）
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param claims   额外声明
     * @return Token字符串
     */
    public String generateToken(Long userId, String username, Map<String, Object> claims) {
        Date now = new Date();
        long expireTime = (expiration != null) ? expiration : DEFAULT_EXPIRATION;
        Date expirationDate = new Date(now.getTime() + expireTime);

        // 添加标准声明
        claims.put("userId", userId);
        claims.put("username", username);

        return Jwts.builder()
                .claims(claims)
                .subject(String.valueOf(userId))
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 生成JWT Token（带额外声明和自定义过期时间）
     *
     * @param userId       用户ID
     * @param username     用户名
     * @param claims       额外声明
     * @param expireSeconds 过期时间（秒）
     * @return Token字符串
     */
    public String generateToken(Long userId, String username, Map<String, Object> claims, long expireSeconds) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expireSeconds * 1000);

        // 添加标准声明
        claims.put("userId", userId);
        claims.put("username", username);

        return Jwts.builder()
                .claims(claims)
                .subject(String.valueOf(userId))
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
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
     * @return true-已过期，false-未过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        } catch (JwtException e) {
            log.warn("Token验证失败: {}", e.getMessage());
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
            log.warn("Token已过期");
            return false;
        } catch (UnsupportedJwtException e) {
            log.warn("不支持的Token格式");
            return false;
        } catch (MalformedJwtException e) {
            log.warn("Token格式错误");
            return false;
        } catch (SecurityException e) {
            log.warn("Token签名验证失败");
            return false;
        } catch (JwtException e) {
            log.warn("Token验证失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取Token过期时间
     *
     * @param token Token字符串
     * @return 过期时间
     */
    public Date getExpirationDate(String token) {
        Claims claims = parseToken(token);
        return claims.getExpiration();
    }

    /**
     * 刷新Token
     *
     * @param token 原Token
     * @return 新Token
     */
    public String refreshToken(String token) {
        Claims claims = parseToken(token);
        Long userId = getUserId(token);
        String username = getUsername(token);

        // 复制原有声明（排除过期时间相关的）
        Map<String, Object> newClaims = new HashMap<>(claims);
        newClaims.remove(Claims.EXPIRATION);
        newClaims.remove(Claims.ISSUED_AT);
        newClaims.remove(Claims.SUBJECT);

        return generateToken(userId, username, newClaims);
    }
}
