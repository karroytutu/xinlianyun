package com.fmc.erp.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fmc.erp.common.enums.ResultCodeEnum;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.system.config.WxMiniAppConfig;
import com.fmc.erp.system.dto.app.WxLoginDTO;
import com.fmc.erp.system.entity.WxUserBindingEntity;
import com.fmc.erp.system.mapper.WxUserBindingMapper;
import com.fmc.erp.system.service.AppTokenService;
import com.fmc.erp.system.service.WxLoginService;
import com.fmc.erp.system.vo.app.AppLoginResultVO;
import com.fmc.erp.system.vo.app.AppProfileVO;
import com.fmc.erp.system.vo.app.AppRefreshTokenVO;
import com.fmc.erp.system.vo.app.CustomerInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 微信登录服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxLoginServiceImpl implements WxLoginService {

    private static final String WX_LOGIN_SUCCESS = "0";

    private final WxMiniAppConfig wxMiniAppConfig;
    private final AppTokenService appTokenService;
    private final WxUserBindingMapper wxUserBindingMapper;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppLoginResultVO wxLogin(WxLoginDTO dto) {
        log.info("微信小程序登录: code={}", dto.getCode());

        // 1. 调用微信API获取openid和session_key
        WxSessionResult wxSession = getWxSession(dto.getCode());
        if (wxSession == null || wxSession.getOpenid() == null) {
            log.error("微信登录失败: 获取openid失败, code={}", dto.getCode());
            throw new BizException(110001, "微信登录失败");
        }

        String openid = wxSession.getOpenid();
        String sessionKey = wxSession.getSessionKey();
        String unionId = wxSession.getUnionid();

        log.info("微信登录成功: openid={}", openid);

        // 2. 查询是否已存在绑定记录
        WxUserBindingEntity binding = wxUserBindingMapper.selectOne(
                new LambdaQueryWrapper<WxUserBindingEntity>()
                        .eq(WxUserBindingEntity::getOpenid, openid)
                        .eq(WxUserBindingEntity::getIsDeleted, 0)
        );

        boolean isFirstLogin = false;
        if (binding == null) {
            // 3. 首次登录，创建绑定记录
            binding = createBinding(openid, unionId, sessionKey);
            isFirstLogin = true;
            log.info("首次登录，创建绑定记录: openid={}", openid);
        } else {
            // 4. 已存在，更新登录信息
            updateBinding(binding, sessionKey);
            log.info("已存在绑定记录，更新登录信息: openid={}, customerId={}", openid, binding.getCustomerId());
        }

        // 5. 检查用户状态
        if (binding.getStatus() != null && binding.getStatus() == 0) {
            log.warn("微信用户已禁用: openid={}", openid);
            throw new BizException(110005, "客户账号已停用");
        }

        // 6. 签发Token（如果有customer_id则使用，否则使用binding的id作为临时标识）
        Long customerId = binding.getCustomerId();
        if (customerId == null) {
            // 未绑定客户，暂时使用binding的id作为临时标识
            customerId = binding.getId();
        }

        String accessToken = appTokenService.generateAccessToken(customerId, openid);
        String refreshToken = appTokenService.generateRefreshToken(customerId, openid);

        // 7. 缓存Token到Redis
        appTokenService.cacheToken(customerId, accessToken, refreshToken);

        // 8. 构建响应
        AppLoginResultVO result = new AppLoginResultVO();
        result.setToken(accessToken);
        result.setRefreshToken(refreshToken);
        result.setExpiresIn(appTokenService.getAccessTokenExpire());

        // 9. 构建客户信息
        CustomerInfoVO customerInfo = new CustomerInfoVO();
        customerInfo.setId(customerId);
        customerInfo.setPhone(binding.getPhone());
        customerInfo.setAvatar(binding.getAvatarUrl());
        customerInfo.setIsFirstLogin(isFirstLogin);

        // 如果已绑定客户，从crm-svc获取客户信息
        if (binding.getCustomerId() != null && !isFirstLogin) {
            // TODO: 通过Feign调用crm-svc获取客户详细信息
            // 这里暂时只返回绑定表中的基本信息
            customerInfo.setCustomerName(binding.getNickname());
        } else {
            customerInfo.setCustomerName(binding.getNickname());
        }

        result.setCustomerInfo(customerInfo);

        log.info("微信登录成功: openid={}, customerId={}, isFirstLogin={}", openid, customerId, isFirstLogin);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppRefreshTokenVO refreshToken(String refreshToken) {
        log.info("刷新Token请求");

        // 1. 验证refreshToken格式
        if (!appTokenService.validateRefreshToken(refreshToken)) {
            log.warn("刷新Token失败: refreshToken无效");
            throw new BizException(110003, "Token刷新失败");
        }

        // 2. 获取客户ID和openid
        Long customerId = appTokenService.getCustomerId(refreshToken);
        String openid = appTokenService.getOpenid(refreshToken);

        if (customerId == null || openid == null) {
            log.warn("刷新Token失败: 无法解析客户信息");
            throw new BizException(110002, "Token无效或已过期");
        }

        // 3. 验证refreshToken是否在Redis中有效
        if (!appTokenService.validateRefreshTokenInCache(customerId, refreshToken)) {
            log.warn("刷新Token失败: refreshToken已失效或已被登出");
            throw new BizException(110002, "Token无效或已过期");
        }

        // 4. 查询绑定记录，验证用户状态
        WxUserBindingEntity binding = wxUserBindingMapper.selectOne(
                new LambdaQueryWrapper<WxUserBindingEntity>()
                        .eq(WxUserBindingEntity::getOpenid, openid)
                        .eq(WxUserBindingEntity::getIsDeleted, 0)
        );

        if (binding == null) {
            log.warn("刷新Token失败: 用户绑定记录不存在");
            throw new BizException(110002, "Token无效或已过期");
        }

        if (binding.getStatus() != null && binding.getStatus() == 0) {
            log.warn("刷新Token失败: 用户已禁用");
            throw new BizException(110005, "客户账号已停用");
        }

        // 5. 生成新的AccessToken
        String newAccessToken = appTokenService.generateAccessToken(customerId, openid);
        String newRefreshToken = appTokenService.generateRefreshToken(customerId, openid);

        // 6. 更新Redis缓存
        appTokenService.cacheToken(customerId, newAccessToken, newRefreshToken);

        // 7. 构建响应
        AppRefreshTokenVO result = new AppRefreshTokenVO();
        result.setToken(newAccessToken);
        result.setRefreshToken(newRefreshToken);
        result.setExpiresIn(appTokenService.getAccessTokenExpire());

        log.info("刷新Token成功: customerId={}", customerId);

        return result;
    }

    @Override
    public AppProfileVO getProfile(Long customerId) {
        log.info("获取客户信息: customerId={}", customerId);

        // 查询绑定记录
        WxUserBindingEntity binding = wxUserBindingMapper.selectOne(
                new LambdaQueryWrapper<WxUserBindingEntity>()
                        .eq(WxUserBindingEntity::getCustomerId, customerId)
                        .eq(WxUserBindingEntity::getIsDeleted, 0)
        );

        if (binding == null) {
            // 如果没有通过customer_id找到，尝试通过id找（未绑定客户的情况）
            binding = wxUserBindingMapper.selectById(customerId);
        }

        if (binding == null) {
            log.warn("客户信息不存在: customerId={}", customerId);
            throw new BizException(113001, "客户信息不存在");
        }

        // 构建基本信息
        AppProfileVO profile = new AppProfileVO();
        profile.setId(customerId);
        profile.setPhone(binding.getPhone());
        profile.setAvatar(binding.getAvatarUrl());

        // 如果已绑定客户，通过Feign调用crm-svc获取详细信息
        if (binding.getCustomerId() != null) {
            // TODO: 通过Feign调用crm-svc获取客户详细信息
            // 这里暂时返回绑定表中的基本信息
            profile.setCustomerName(binding.getNickname());
        } else {
            profile.setCustomerName(binding.getNickname());
        }

        return profile;
    }

    /**
     * 调用微信API获取openid和session_key
     *
     * @param code 微信登录code
     * @return 微信会话结果
     */
    private WxSessionResult getWxSession(String code) {
        try {
            String url = wxMiniAppConfig.getJscode2SessionUrl(code);
            log.debug("微信登录URL: {}", url);

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            String body = response.getBody();

            if (body == null) {
                log.error("微信API返回空响应");
                return null;
            }

            log.debug("微信API响应: {}", body);

            @SuppressWarnings("unchecked")
            Map<String, Object> result = objectMapper.readValue(body, Map.class);

            String errcode = String.valueOf(result.get("errcode"));
            if (!WX_LOGIN_SUCCESS.equals(errcode) && result.get("errcode") != null) {
                String errmsg = (String) result.get("errmsg");
                log.error("微信登录失败: errcode={}, errmsg={}", errcode, errmsg);
                return null;
            }

            WxSessionResult sessionResult = new WxSessionResult();
            sessionResult.setOpenid((String) result.get("openid"));
            sessionResult.setSessionKey((String) result.get("session_key"));
            sessionResult.setUnionid((String) result.get("unionid"));

            return sessionResult;
        } catch (Exception e) {
            log.error("调用微信API失败", e);
            return null;
        }
    }

    /**
     * 创建微信用户绑定记录
     *
     * @param openid     微信openid
     * @param unionId    微信unionid
     * @param sessionKey 会话密钥
     * @return 绑定记录
     */
    private WxUserBindingEntity createBinding(String openid, String unionId, String sessionKey) {
        WxUserBindingEntity binding = new WxUserBindingEntity();
        binding.setOpenid(openid);
        binding.setUnionId(unionId);
        binding.setSessionKey(encryptSessionKey(sessionKey));
        binding.setLoginCount(1);
        binding.setLastLoginTime(LocalDateTime.now());
        binding.setStatus(1);
        binding.setIsDeleted(0);
        binding.setVersion(0L);

        wxUserBindingMapper.insert(binding);

        return binding;
    }

    /**
     * 更新微信用户绑定记录
     *
     * @param binding    绑定记录
     * @param sessionKey 会话密钥
     */
    private void updateBinding(WxUserBindingEntity binding, String sessionKey) {
        binding.setSessionKey(encryptSessionKey(sessionKey));
        binding.setLastLoginTime(LocalDateTime.now());
        binding.setLoginCount(binding.getLoginCount() + 1);

        wxUserBindingMapper.updateById(binding);
    }

    /**
     * 加密session_key
     * 使用AES加密存储敏感信息
     *
     * @param sessionKey 原始session_key
     * @return 加密后的session_key
     */
    private String encryptSessionKey(String sessionKey) {
        if (sessionKey == null) {
            return null;
        }
        // 使用简单的AES加密（实际项目中应使用更安全的加密方式）
        try {
            return SecureUtil.aes(getAesKey()).encryptHex(sessionKey);
        } catch (Exception e) {
            log.warn("加密session_key失败，使用原始值", e);
            return sessionKey;
        }
    }

    /**
     * 获取AES加密密钥
     * 从配置中获取或使用默认值
     *
     * @return AES密钥字节数组
     */
    private byte[] getAesKey() {
        // 使用配置中的JWT密钥作为AES密钥（取前16字节）
        String secret = wxMiniAppConfig.getAppSecret();
        if (secret == null || secret.length() < 16) {
            secret = "fmc-erp-aes-key-16";
        }
        return secret.substring(0, 16).getBytes();
    }

    /**
     * 微信会话结果
     */
    @lombok.Data
    private static class WxSessionResult {
        private String openid;
        private String sessionKey;
        private String unionid;
    }
}
