package com.fmc.erp.crm.vo.app;

import lombok.Data;

import java.io.Serializable;

/**
 * C端收货地址VO
 * <p>
 * 用于展示客户收货地址信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppAddressVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 地址ID
     */
    private Long addressId;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String phone;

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
    private String detailAddress;

    /**
     * 完整地址（省+市+区+详细地址）
     */
    private String fullAddress;

    /**
     * 是否默认地址
     */
    private Boolean isDefault;
}
