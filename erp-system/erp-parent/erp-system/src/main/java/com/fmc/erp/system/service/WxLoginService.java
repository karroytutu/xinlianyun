package com.fmc.erp.system.service;

import com.fmc.erp.system.dto.app.WxLoginDTO;
import com.fmc.erp.system.vo.app.AppLoginResultVO;
import com.fmc.erp.system.vo.app.AppProfileVO;
import com.fmc.erp.system.vo.app.AppRefreshTokenVO;

/**
 * 微信登录服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface WxLoginService {

    /**
     * 微信小程序登录
     *
     * @param dto 微信登录DTO
     * @return 登录响应
     */
    AppLoginResultVO wxLogin(WxLoginDTO dto);

    /**
     * 刷新Token
     *
     * @param refreshToken 刷新令牌
     * @return 新Token响应
     */
    AppRefreshTokenVO refreshToken(String refreshToken);

    /**
     * 获取当前登录客户信息
     *
     * @param customerId 客户ID
     * @return 客户信息
     */
    AppProfileVO getProfile(Long customerId);
}
