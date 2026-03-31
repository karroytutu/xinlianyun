package com.fmc.erp.basics.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 车辆查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VehicleQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 车辆编码
     */
    private String vehicleCode;

    /**
     * 车牌号
     */
    private String plateNumber;

    /**
     * 车辆类型：1-小型货车 2-中型货车 3-大型货车 4-冷藏车
     */
    private Integer vehicleType;

    /**
     * 所属仓库ID
     */
    private Long warehouseId;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;
}
