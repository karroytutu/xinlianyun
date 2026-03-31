package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 供应商创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SupplierCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 供应商编码
     */
    @NotBlank(message = "供应商编码不能为空")
    @Size(max = 50, message = "供应商编码不能超过50个字符")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @NotBlank(message = "供应商名称不能为空")
    @Size(max = 200, message = "供应商名称不能超过200个字符")
    private String supplierName;

    /**
     * 供应商等级：1-一级 2-二级 3-三级
     */
    private Integer supplierLevel;

    /**
     * 联系人
     */
    @Size(max = 50, message = "联系人不能超过50个字符")
    private String contact;

    /**
     * 联系电话
     */
    @Size(max = 20, message = "联系电话不能超过20个字符")
    private String phone;

    /**
     * 邮箱
     */
    @Size(max = 100, message = "邮箱不能超过100个字符")
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 地址
     */
    @Size(max = 500, message = "地址不能超过500个字符")
    private String address;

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
     * 税号
     */
    @Size(max = 50, message = "税号不能超过50个字符")
    private String taxNo;

    /**
     * 账期（天）
     */
    private Integer paymentDays;

    /**
     * 信用额度
     */
    private BigDecimal creditLimit;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
