package com.fmc.erp.crm.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * C端客户信息VO
 * <p>
 * 用于展示当前登录客户的详细信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppCustomerProfileVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 客户类型：1-超市 2-便利店 3-二批商 4-KA客户
     */
    private Integer customerType;

    /**
     * 客户类型名称
     */
    private String customerTypeName;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 状态：1-潜在 2-正式 3-停用 4-黑名单
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 信用额度
     */
    private BigDecimal creditLimit;

    /**
     * 已用额度
     */
    private BigDecimal creditUsed;

    /**
     * 可用信用额度
     */
    private BigDecimal availableCredit;

    /**
     * 账期（天）
     */
    private Integer paymentDays;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区/县
     */
    private String district;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 营业执照号
     */
    private String businessLicense;

    /**
     * 累计订单数
     */
    private Integer totalOrderCount;

    /**
     * 累计订单金额
     */
    private BigDecimal totalOrderAmount;
}
