package com.fmc.erp.order.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 退换货更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReturnOrderUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 退货原因
     */
    @Size(max = 500, message = "退货原因不能超过500个字符")
    private String returnReason;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
