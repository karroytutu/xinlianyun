package com.fmc.erp.common.dto.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单状态更新DTO
 * <p>
 * 供服务间调用使用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单状态
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
