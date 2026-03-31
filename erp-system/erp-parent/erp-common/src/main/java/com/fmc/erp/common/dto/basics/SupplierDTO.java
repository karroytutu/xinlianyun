package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 供应商信息DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SupplierDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 供应商ID */
    private Long id;

    /** 供应商编码 */
    private String supplierCode;

    /** 供应商名称 */
    private String supplierName;

    /** 供应商等级：1-战略 2-重点 3-普通 */
    private Integer supplierLevel;

    /** 联系人 */
    private String contact;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 地址 */
    private String address;

    /** 账期（天） */
    private Integer paymentDays;

    /** 信用额度 */
    private BigDecimal creditLimit;

    /** 状态：1-合作中 0-已停用 */
    private Integer status;
}
