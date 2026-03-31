package com.fmc.erp.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 微信小程序配置
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "erp.wx.miniapp")
public class WxMiniAppConfig {

    /**
     * 小程序AppID
     */
    private String appId;

    /**
     * 小程序AppSecret
     */
    private String appSecret;

    /**
     * 微信登录URL
     */
    private static final String JSCODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session?appid={appid}&secret={secret}&js_code={code}&grant_type=authorization_code";

    /**
     * 获取微信登录URL
     *
     * @param code 微信登录code
     * @return 完整URL
     */
    public String getJscode2SessionUrl(String code) {
        return JSCODE2SESSION_URL
                .replace("{appid}", appId)
                .replace("{secret}", appSecret)
                .replace("{code}", code);
    }
}
