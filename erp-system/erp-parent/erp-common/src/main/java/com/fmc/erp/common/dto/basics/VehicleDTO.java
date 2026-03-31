package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 车辆信息DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VehicleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 车辆ID */
    private Long id;

    /** 车辆编码 */
    private String vehicleCode;

    /** 车牌号 */
    private String plateNumber;

    /** 车辆类型：1-厢式货车 2-面包车 3-冷链车 */
    private Integer vehicleType;

    /** 司机姓名 */
    private String driverName;

    /** 司机电话 */
    private String driverPhone;

    /** 载重（吨） */
    private BigDecimal loadCapacity;

    /** 容积（立方米） */
    private BigDecimal volumeCapacity;

    /** 所属仓库ID */
    private Long warehouseId;

    /** 所属仓库名称 */
    private String warehouseName;

    /** 状态：1-可用 0-停用 */
    private Integer status;
}
