package com.fmc.erp.crm.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 联系人VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ContactVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 联系人ID
     */
    private Long id;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 职位
     */
    private String position;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 微信号
     */
    private String wechat;

    /**
     * 是否默认联系人：0-否 1-是
     */
    private Integer isDefault;

    /**
     * 是否默认联系人名称
     */
    private String isDefaultName;

    /**
     * 是否决策人：0-否 1-是
     */
    private Integer isDecisionMaker;

    /**
     * 是否决策人名称
     */
    private String isDecisionMakerName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
