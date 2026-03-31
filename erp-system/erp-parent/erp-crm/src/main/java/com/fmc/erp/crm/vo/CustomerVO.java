package com.fmc.erp.crm.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 客户VO
 * <p>
 * 客户列表展示用视图对象
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CustomerVO implements Serializable {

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
     * 客户类型：1-超市 2-便利店 3-二批商 4-KA客户
     */
    private Integer customerType;

    /**
     * 客户类型名称
     */
    private String customerTypeName;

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
     * 负责销售员ID
     */
    private Long salespersonId;

    /**
     * 负责销售员姓名
     */
    private String salespersonName;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 城市
     */
    private String city;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 累计订单数
     */
    private Integer totalOrderCount;

    /**
     * 累计订单金额
     */
    private BigDecimal totalOrderAmount;

    /**
     * 最后下单时间
     */
    private LocalDateTime lastOrderTime;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
