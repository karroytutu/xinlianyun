package com.fmc.erp.system.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * C端客户个人信息响应VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppProfileVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    private Long id;

    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 客户类型：1-超市 2-便利店 3-餐饮 4-其他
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
     * 头像
     */
    private String avatar;

    /**
     * 状态：1-潜在 2-正式 3-暂停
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
     * 可用额度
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
     * 总订单数
     */
    private Integer totalOrderCount;

    /**
     * 总订单金额
     */
    private BigDecimal totalOrderAmount;
}
