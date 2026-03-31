package com.fmc.erp.basics.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 仓库库位更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class WarehouseLocationUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库位ID
     */
    @NotNull(message = "库位ID不能为空")
    private Long id;

    /**
     * 库位名称
     */
    @Size(max = 100, message = "库位名称不能超过100个字符")
    private String locationName;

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
