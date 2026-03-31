package com.fmc.erp.crm.dto.app;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * C端收货地址DTO
 * <p>
 * 用于新增和修改收货地址
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppAddressDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 联系人姓名
     */
    @NotBlank(message = "联系人姓名不能为空")
    @Size(max = 50, message = "联系人姓名不能超过50个字符")
    private String contactName;

    /**
     * 联系电话
     */
    @NotBlank(message = "联系电话不能为空")
    @Size(max = 20, message = "联系电话不能超过20个字符")
    private String phone;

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
    @NotBlank(message = "详细地址不能为空")
    @Size(max = 200, message = "详细地址不能超过200个字符")
    private String detailAddress;

    /**
     * 是否默认地址
     */
    private Boolean isDefault;
}
