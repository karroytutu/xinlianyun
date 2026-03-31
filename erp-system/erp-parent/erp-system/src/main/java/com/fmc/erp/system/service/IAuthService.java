package com.fmc.erp.system.service;

import com.fmc.erp.system.dto.LoginDTO;
import com.fmc.erp.system.vo.LoginVO;
import com.fmc.erp.system.vo.UserInfoVO;

/**
 * 认证服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IAuthService {

    /**
     * 用户登录
     *
     * @param dto 登录DTO
     * @return 登录响应VO
     */
    LoginVO login(LoginDTO dto);

    /**
     * 用户登出
     */
    void logout();

    /**
     * 刷新Token
     *
     * @param refreshToken 刷新令牌
     * @return 新的登录响应VO
     */
    LoginVO refreshToken(String refreshToken);

    /**
     * 获取当前用户信息
     *
     * @return 用户信息VO
     */
    UserInfoVO getCurrentUserInfo();
}
