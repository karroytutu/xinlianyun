package com.fmc.erp.crm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 联系人实体
 * <p>
 * 对应数据库表：crm_contact
 * 用于管理客户联系人信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_contact")
public class ContactEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余）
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
     * 是否决策人：0-否 1-是
     */
    private Integer isDecisionMaker;

    /**
     * 备注
     */
    private String remark;
}
