package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 仓库汇总VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class WarehouseSummaryVO {

    /**
     * 仓库列表
     */
    private List<WarehouseItemVO> warehouses;

    @Data
    public static class WarehouseItemVO {
        private Long warehouseId;
        private String warehouseName;
        private String address;
        private Integer skuCount;
        private BigDecimal totalQuantity;
        private BigDecimal totalAmount;
        private BigDecimal utilizationRate;
        private Integer alertCount;
        private LocalDateTime lastInboundTime;
        private LocalDateTime lastOutboundTime;
    }
}
