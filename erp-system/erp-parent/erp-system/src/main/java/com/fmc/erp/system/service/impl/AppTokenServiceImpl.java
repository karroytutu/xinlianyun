package com.fmc.erp.system.service.impl;

import com.fmc.erp.system.config.AppJwtConfig;
import com.fmc.erp.system.service.AppTokenService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * C端Token服务实现类
 * <p>
 * 使用与B端不同的密钥，Token的type字段为"customer"
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppTokenServiceImpl implements AppTokenService {

    /**
     * Redis AccessToken缓存Key前缀
     */
    private static final String TOKEN_KEY_PREFIX = "erp:app:customer:token:";

    /**
     * Redis RefreshToken缓存Key前缀
     */
    private static final String REFRESH_TOKEN_KEY_PREFIX = "erp:app:customer:refresh:";

    private final AppJwtConfig appJwtConfig;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public String generateAccessToken(Long customerId, String openid) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + appJwtConfig.getAccessTokenExpire() * 1000);

        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "customer");
        claims.put("openid", openid);

        return Jwts.builder()
                .claims(claims)
                .subject(String.valueOf(customerId))
                .issuer(appJwtConfig.getIssuer())
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    @Override
    public String generateRefreshToken(Long customerId, String openid) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + appJwtConfig.getRefreshTokenExpire() * 1000);

        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");
        claims.put("openid", openid);

        return Jwts.builder()
                .claims(claims)
                .subject(String.valueOf(customerId))
                .issuer(appJwtConfig.getIssuer())
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    @Override
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            // 校验Token类型
            Claims claims = parseToken(token);
            String tokenType = (String) claims.get("type");
            return "customer".equals(tokenType);
        } catch (ExpiredJwtException e) {
            log.warn("C端Token已过期");
            return false;
        } catch (JwtException e) {
            log.warn("C端Token验证失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean validateRefreshToken(String refreshToken) {
        try {
            Claims claims = parseToken(refreshToken);
            String tokenType = (String) claims.get("type");
            return "refresh".equals(tokenType);
        } catch (ExpiredJwtException e) {
            log.warn("C端RefreshToken已过期");
            return false;
        } catch (JwtException e) {
            log.warn("C端RefreshToken验证失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public Long getCustomerId(String token) {
        try {
            Claims claims = parseToken(token);
            String subject = claims.getSubject();
            return StringUtils.hasText(subject) ? Long.parseLong(subject) : null;
        } catch (NumberFormatException e) {
            log.warn("C端Token中customerId格式错误");
            return null;
        }
    }

    @Override
    public String getOpenid(String token) {
        Claims claims = parseToken(token);
        return (String) claims.get("openid");
    }

    @Override
    public Long getAccessTokenExpire() {
        return appJwtConfig.getAccessTokenExpire();
    }

    @Override
    public Long getRefreshTokenExpire() {
        return appJwtConfig.getRefreshTokenExpire();
    }

    @Override
    public void cacheToken(Long customerId, String accessToken, String refreshToken) {
        String tokenKey = TOKEN_KEY_PREFIX + customerId;
        String refreshTokenKey = REFRESH_TOKEN_KEY_PREFIX + customerId;

        stringRedisTemplate.opsForValue().set(tokenKey, accessToken, 
                appJwtConfig.getAccessTokenExpire(), TimeUnit.SECONDS);
        stringRedisTemplate.opsForValue().set(refreshTokenKey, refreshToken, 
                appJwtConfig.getRefreshTokenExpire(), TimeUnit.SECONDS);

        log.debug("C端Token已缓存: customerId={}", customerId);
    }

    @Override
    public boolean validateRefreshTokenInCache(Long customerId, String refreshToken) {
        String refreshTokenKey = REFRESH_TOKEN_KEY_PREFIX + customerId;
        String cachedRefreshToken = stringRedisTemplate.opsForValue().get(refreshTokenKey);

        if (cachedRefreshToken == null) {
            log.warn("C端RefreshToken在Redis中不存在: customerId={}", customerId);
            return false;
        }

        if (!cachedRefreshToken.equals(refreshToken)) {
            log.warn("C端RefreshToken与Redis中不匹配: customerId={}", customerId);
            return false;
        }

        return true;
    }

    @Override
    public void clearTokenCache(Long customerId) {
        String tokenKey = TOKEN_KEY_PREFIX + customerId;
        String refreshTokenKey = REFRESH_TOKEN_KEY_PREFIX + customerId;
        stringRedisTemplate.delete(tokenKey);
        stringRedisTemplate.delete(refreshTokenKey);
        log.debug("C端Token缓存已清除: customerId={}", customerId);
    }

    /**
     * 解析Token
     *
     * @param token Token字符串
     * @return Claims
     * @throws JwtException Token无效时抛出
     */
    private Claims parseToken(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 获取签名密钥
     *
     * @return SecretKey
     */
    private SecretKey getSigningKey() {
        String secret = appJwtConfig.getSecret();
        // 确保密钥长度至少256位（32字节）
        if (secret.length() < 32) {
            secret = String.format("%-32s", secret).replace(' ', '0');
        }
        // 使用Base64编码密钥
        byte[] keyBytes = Base64.getEncoder().encode(secret.getBytes(StandardCharsets.UTF_8));
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
