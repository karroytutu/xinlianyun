package com.fmc.erp.common.dto.wms;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 库存批量查询请求DTO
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
public class InventoryBatchQueryRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * SKU ID列表
     */
    @NotEmpty(message = "SKU列表不能为空")
    @Size(max = 100, message = "单次最多查询100个SKU")
    private List<Long> skuIds;
}
