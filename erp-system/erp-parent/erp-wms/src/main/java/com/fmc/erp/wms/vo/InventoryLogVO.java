package com.fmc.erp.wms.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存变动日志VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InventoryLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 日志ID
     */
    private Long id;

    /**
     * 仓库ID
     */
    private Long warehouseId;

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
     * 变动类型：1-入库 2-出库 3-预留 4-释放 5-冻结 6-解冻 7-调整 8-盘点
     */
    private Integer changeType;

    /**
     * 变动类型名称
     */
    private String changeTypeName;

    /**
     * 变动数量（正数增加，负数减少）
     */
    private BigDecimal changeQty;

    /**
     * 变动前数量
     */
    private BigDecimal beforeQty;

    /**
     * 变动后数量
     */
    private BigDecimal afterQty;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 来源单据编号
     */
    private String sourceNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
