package com.fmc.erp.basics.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 仓库库区VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class WarehouseZoneVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库区ID
     */
    private Long id;

    /**
     * 库区编码
     */
    private String zoneCode;

    /**
     * 库区名称
     */
    private String zoneName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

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
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
