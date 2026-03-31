package com.fmc.erp.basics.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 仓库库位VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class WarehouseLocationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库位ID
     */
    private Long id;

    /**
     * 库位编码
     */
    private String locationCode;

    /**
     * 库位名称
     */
    private String locationName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 库区ID
     */
    private Long zoneId;

    /**
     * 排号
     */
    private String rowNo;

    /**
     * 列号
     */
    private String columnNo;

    /**
     * 层号
     */
    private String layerNo;

    /**
     * 库位类型：1-货架 2-地堆 3-周转箱
     */
    private Integer locationType;

    /**
     * 最大承重（kg）
     */
    private BigDecimal maxWeight;

    /**
     * 最大容积（立方米）
     */
    private BigDecimal maxVolume;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 当前存放商品ID
     */
    private Long currentProductId;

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
