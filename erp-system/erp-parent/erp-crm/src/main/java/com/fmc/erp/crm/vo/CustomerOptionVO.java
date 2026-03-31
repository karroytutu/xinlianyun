package com.fmc.erp.crm.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 客户下拉选项VO
 * <p>
 * 用于订单选择客户等场景的下拉列表
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CustomerOptionVO implements Serializable {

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
     * 联系电话
     */
    private String phone;

    /**
     * 客户类型
     */
    private Integer customerType;

    /**
     * 客户类型名称
     */
    private String customerTypeName;
}
