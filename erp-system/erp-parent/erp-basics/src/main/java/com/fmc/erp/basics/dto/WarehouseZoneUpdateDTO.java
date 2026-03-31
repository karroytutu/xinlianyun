package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 仓库库区更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class WarehouseZoneUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库区ID
     */
    @NotNull(message = "库区ID不能为空")
    private Long id;

    /**
     * 库区名称
     */
    @Size(max = 100, message = "库区名称不能超过100个字符")
    private String zoneName;

    /**
     * 库区类型：1-存储区 2-拣货区 3-退货区 4-暂存区
     */
    private Integer zoneType;

    /**
     * 面积（平方米）
     */
    private BigDecimal area;

    /**
     * 容量（件）
     */
    private Integer capacity;

    /**
     * 最低温度
     */
    private BigDecimal temperatureMin;

    /**
     * 最高温度
     */
    private BigDecimal temperatureMax;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
