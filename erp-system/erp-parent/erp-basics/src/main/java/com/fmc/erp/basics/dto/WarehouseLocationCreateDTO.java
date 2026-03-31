package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 仓库库位创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class WarehouseLocationCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库位编码
     */
    @NotBlank(message = "库位编码不能为空")
    @Size(max = 50, message = "库位编码不能超过50个字符")
    private String locationCode;

    /**
     * 库位名称
     */
    @NotBlank(message = "库位名称不能为空")
    @Size(max = 100, message = "库位名称不能超过100个字符")
    private String locationName;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * 库区ID
     */
    @NotNull(message = "库区ID不能为空")
    private Long zoneId;

    /**
     * 排号
     */
    @Size(max = 20, message = "排号不能超过20个字符")
    private String rowNo;

    /**
     * 列号
     */
    @Size(max = 20, message = "列号不能超过20个字符")
    private String columnNo;

    /**
     * 层号
     */
    @Size(max = 20, message = "层号不能超过20个字符")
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
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
