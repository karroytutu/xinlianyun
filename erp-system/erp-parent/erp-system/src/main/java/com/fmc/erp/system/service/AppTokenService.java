package com.fmc.erp.system.service;

/**
 * C端Token服务接口
 * <p>
 * 负责C端JWT Token的生成、验证和刷新
 * 使用与B端不同的密钥和claim结构
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface AppTokenService {

    /**
     * 生成AccessToken
     *
     * @param customerId 客户ID
     * @param openid     微信openid
     * @return AccessToken
     */
    String generateAccessToken(Long customerId, String openid);

    /**
     * 生成RefreshToken
     *
     * @param customerId 客户ID
     * @param openid     微信openid
     * @return RefreshToken
     */
    String generateRefreshToken(Long customerId, String openid);

    /**
     * 验证Token是否有效
     *
     * @param token Token字符串
     * @return true-有效，false-无效
     */
    boolean validateToken(String token);

    /**
     * 验证RefreshToken是否有效
     *
     * @param refreshToken RefreshToken字符串
     * @return true-有效，false-无效
     */
    boolean validateRefreshToken(String refreshToken);

    /**
     * 从Token中获取客户ID
     *
     * @param token Token字符串
     * @return 客户ID
     */
    Long getCustomerId(String token);

    /**
     * 从Token中获取openid
     *
     * @param token Token字符串
     * @return openid
     */
    String getOpenid(String token);

    /**
     * 获取AccessToken有效期（秒）
     *
     * @return 有效期
     */
    Long getAccessTokenExpire();

    /**
     * 获取RefreshToken有效期（秒）
     *
     * @return 有效期
     */
    Long getRefreshTokenExpire();

    /**
     * 将Token缓存到Redis
     *
     * @param customerId 客户ID
     * @param accessToken  AccessToken
     * @param refreshToken RefreshToken
     */
    void cacheToken(Long customerId, String accessToken, String refreshToken);

    /**
     * 验证RefreshToken是否在Redis中有效
     *
     * @param customerId   客户ID
     * @param refreshToken RefreshToken
     * @return true-有效，false-无效
     */
    boolean validateRefreshTokenInCache(Long customerId, String refreshToken);

    /**
     * 清除Token缓存
     *
     * @param customerId 客户ID
     */
    void clearTokenCache(Long customerId);
}
