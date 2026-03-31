package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 仓库更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class WarehouseUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long id;

    /**
     * 仓库名称
     */
    @Size(max = 100, message = "仓库名称不能超过100个字符")
    private String warehouseName;

    /**
     * 仓库类型：1-普通仓 2-冷藏仓 3-恒温仓
     */
    private Integer warehouseType;

    /**
     * 详细地址
     */
    @Size(max = 500, message = "详细地址不能超过500个字符")
    private String address;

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
     * 区县
     */
    @Size(max = 50, message = "区县不能超过50个字符")
    private String district;

    /**
     * 负责人姓名
     */
    @Size(max = 50, message = "负责人姓名不能超过50个字符")
    private String managerName;

    /**
     * 负责人电话
     */
    @Size(max = 20, message = "负责人电话不能超过20个字符")
    private String managerPhone;

    /**
     * 容量（件）
     */
    private Integer capacity;

    /**
     * 面积（平方米）
     */
    private BigDecimal area;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
