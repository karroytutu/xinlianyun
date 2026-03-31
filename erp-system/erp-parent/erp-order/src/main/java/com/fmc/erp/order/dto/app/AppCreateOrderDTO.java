package com.fmc.erp.order.dto.app;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * C端创建订单请求DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppCreateOrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 收货地址ID
     */
    private Long addressId;

    /**
     * 收货人姓名
     */
    @NotNull(message = "收货人姓名不能为空")
    private String receiverName;

    /**
     * 收货人电话
     */
    @NotNull(message = "收货人电话不能为空")
    private String receiverPhone;

    /**
     * 省
     */
    private String province;

    /**
     * 市
     */
    private String city;

    /**
     * 区
     */
    private String district;

    /**
     * 详细地址
     */
    @NotNull(message = "详细地址不能为空")
    private String detailAddress;

    /**
     * 订单明细列表
     */
    @NotEmpty(message = "订单明细不能为空")
    @Valid
    private List<AppCreateOrderItemDTO> items;

    /**
     * 优惠券ID
     */
    private Long couponId;

    /**
     * 备注
     */
    private String remark;
}
