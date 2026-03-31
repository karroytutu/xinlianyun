package com.fmc.erp.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 微信用户绑定实体
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_wx_user_binding")
public class WxUserBindingEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 微信openid
     */
    private String openid;

    /**
     * 微信unionid（可选）
     */
    private String unionId;

    /**
     * 关联CRM客户ID，可为空表示未绑定客户
     */
    private Long customerId;

    /**
     * 微信session_key（加密存储）
     */
    private String sessionKey;

    /**
     * 微信昵称
     */
    private String nickname;

    /**
     * 微信头像URL
     */
    private String avatarUrl;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 登录次数
     */
    private Integer loginCount;

    /**
     * 状态：1-正常 0-禁用
     */
    private Integer status;
}
