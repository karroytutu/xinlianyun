package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 财务账户实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_account")
public class Account extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 账户编码
     */
    private String accountCode;

    /**
     * 账户名称
     */
    private String accountName;

    /**
     * 账户类型：1-银行账户 2-现金账户 3-第三方支付
     */
    private Integer accountType;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 银行账号
     */
    private String bankAccount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 当前余额
     */
    private BigDecimal balance;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 是否默认账户：1-是 0-否
     */
    private Integer isDefault;

    /**
     * 备注
     */
    private String remark;
}
