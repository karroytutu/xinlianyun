package com.fmc.erp.crm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 客户实体
 * <p>
 * 对应数据库表：crm_customer
 * 用于管理客户档案信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_customer")
public class CustomerEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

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
     * 状态：1-潜在 2-正式 3-停用 4-黑名单
     */
    private Integer status;

    /**
     * 信用额度
     */
    private BigDecimal creditLimit;

    /**
     * 已用额度
     */
    private BigDecimal creditUsed;

    /**
     * 账期（天）
     */
    private Integer paymentDays;

    /**
     * 负责销售员ID
     */
    private Long salespersonId;

    /**
     * 负责销售员姓名（冗余）
     */
    private String salespersonName;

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
     * 联系电话
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 传真
     */
    private String fax;

    /**
     * 营业执照号
     */
    private String businessLicense;

    /**
     * 税号
     */
    private String taxNumber;

    /**
     * 开户银行
     */
    private String bankName;

    /**
     * 银行账号
     */
    private String bankAccount;

    /**
     * 累计订单数
     */
    private Integer totalOrderCount;

    /**
     * 累计订单金额
     */
    private BigDecimal totalOrderAmount;

    /**
     * 累计已付金额
     */
    private BigDecimal totalPaidAmount;

    /**
     * 最后下单时间
     */
    private LocalDateTime lastOrderTime;

    /**
     * 最后收款时间
     */
    private LocalDateTime lastPaymentTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 获取可用信用额度
     *
     * @return 可用信用额度
     */
    public BigDecimal getAvailableCredit() {
        if (creditLimit == null) {
            return BigDecimal.ZERO;
        }
        if (creditUsed == null) {
            return creditLimit;
        }
        return creditLimit.subtract(creditUsed);
    }
}
