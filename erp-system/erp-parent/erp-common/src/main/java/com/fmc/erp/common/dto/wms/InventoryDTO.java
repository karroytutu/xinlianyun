package com.fmc.erp.common.dto.wms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 库存信息DTO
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
public class InventoryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库存ID
     */
    private Long id;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 总库存
     */
    private BigDecimal totalQty;

    /**
     * 预留库存
     */
    private BigDecimal reservedQty;

    /**
     * 冻结库存
     */
    private BigDecimal frozenQty;

    /**
     * 可用库存
     */
    private BigDecimal availableQty;

    /**
     * 在途库存
     */
    private BigDecimal inTransitQty;

    /**
     * 成本价
     */
    private BigDecimal costPrice;
}
