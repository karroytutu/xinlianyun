package com.fmc.erp.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 客户创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CustomerCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 客户编码（可选，为空时自动生成）
     */
    @Size(max = 50, message = "客户编码不能超过50个字符")
    private String customerCode;

    /**
     * 客户名称
     */
    @NotBlank(message = "客户名称不能为空")
    @Size(max = 200, message = "客户名称不能超过200个字符")
    private String customerName;

    /**
     * 客户类型：1-超市 2-便利店 3-二批商 4-KA客户
     */
    @NotNull(message = "客户类型不能为空")
    private Integer customerType;

    /**
     * 负责销售员ID
     */
    private Long salespersonId;

    /**
     * 负责销售员姓名
     */
    @Size(max = 50, message = "销售员姓名不能超过50个字符")
    private String salespersonName;

    /**
     * 省份
     */
    @Size(max = 50, message = "省份不能超过50个字符")
    private String province;

    /**
     * 城市
     */
    @Size(max = 50, message = "城市不能超过50个字符")
    private String city;

    /**
     * 区/县
     */
    @Size(max = 50, message = "区/县不能超过50个字符")
    private String district;

    /**
     * 详细地址
     */
    @Size(max = 500, message = "详细地址不能超过500个字符")
    private String address;

    /**
     * 联系电话
     */
    @Size(max = 20, message = "联系电话不能超过20个字符")
    private String phone;

    /**
     * 邮箱
     */
    @Size(max = 100, message = "邮箱不能超过100个字符")
    private String email;

    /**
     * 传真
     */
    @Size(max = 20, message = "传真不能超过20个字符")
    private String fax;

    /**
     * 营业执照号
     */
    @Size(max = 50, message = "营业执照号不能超过50个字符")
    private String businessLicense;

    /**
     * 税号
     */
    @Size(max = 50, message = "税号不能超过50个字符")
    private String taxNumber;

    /**
     * 开户银行
     */
    @Size(max = 100, message = "开户银行不能超过100个字符")
    private String bankName;

    /**
     * 银行账号
     */
    @Size(max = 50, message = "银行账号不能超过50个字符")
    private String bankAccount;

    /**
     * 信用额度（可选，为空时根据客户类型设置默认值）
     */
    private BigDecimal creditLimit;

    /**
     * 账期（天）（可选，为空时根据客户类型设置默认值）
     */
    private Integer paymentDays;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
