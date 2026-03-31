package com.fmc.erp.wms.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 盘点明细VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class StockCheckItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    private Long id;

    /**
     * 盘点单ID
     */
    private Long checkId;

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
     * 账面数量
     */
    private BigDecimal bookQty;

    /**
     * 实盘数量
     */
    private BigDecimal actualQty;

    /**
     * 差异数量
     */
    private BigDecimal diffQty;

    /**
     * 差异类型：0-无差异 1-盘盈 2-盘亏
     */
    private Integer diffType;

    /**
     * 差异类型名称
     */
    private String diffTypeName;

    /**
     * 盘点库位
     */
    private String locationCode;

    /**
     * 是否已盘点：0-否 1-是
     */
    private Integer isChecked;

    /**
     * 盘点时间
     */
    private LocalDateTime checkedAt;

    /**
     * 备注
     */
    private String remark;
}
