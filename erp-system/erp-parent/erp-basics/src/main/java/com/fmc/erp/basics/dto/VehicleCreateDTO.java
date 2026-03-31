package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 车辆创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VehicleCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 车辆编码
     */
    @NotBlank(message = "车辆编码不能为空")
    @Size(max = 50, message = "车辆编码不能超过50个字符")
    private String vehicleCode;

    /**
     * 车牌号
     */
    @NotBlank(message = "车牌号不能为空")
    @Size(max = 20, message = "车牌号不能超过20个字符")
    private String plateNumber;

    /**
     * 车辆类型：1-小型货车 2-中型货车 3-大型货车 4-冷藏车
     */
    private Integer vehicleType;

    /**
     * 司机姓名
     */
    @Size(max = 50, message = "司机姓名不能超过50个字符")
    private String driverName;

    /**
     * 司机电话
     */
    @Size(max = 20, message = "司机电话不能超过20个字符")
    private String driverPhone;

    /**
     * 载重（kg）
     */
    private BigDecimal loadCapacity;

    /**
     * 容积（立方米）
     */
    private BigDecimal volumeCapacity;

    /**
     * 所属仓库ID
     */
    private Long warehouseId;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
