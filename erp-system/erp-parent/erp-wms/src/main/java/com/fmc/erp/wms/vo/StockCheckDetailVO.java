package com.fmc.erp.wms.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 盘点单详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class StockCheckDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 盘点单ID
     */
    private Long id;

    /**
     * 盘点单号
     */
    private String checkNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 盘点类型：1-全盘 2-抽盘 3-循环盘
     */
    private Integer checkType;

    /**
     * 盘点类型名称
     */
    private String checkTypeName;

    /**
     * 状态：1-待盘点 2-盘点中 3-待审核 4-已完成 5-已取消
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 盘点SKU总数
     */
    private Integer totalSkuCount;

    /**
     * 已盘点SKU数
     */
    private Integer checkedSkuCount;

    /**
     * 差异SKU数
     */
    private Integer diffCount;

    /**
     * 账面总数量
     */
    private BigDecimal totalBookQty;

    /**
     * 实盘总数量
     */
    private BigDecimal totalActualQty;

    /**
     * 差异总数量
     */
    private BigDecimal totalDiffQty;

    /**
     * 开始盘点时间
     */
    private LocalDateTime startedAt;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 盘点明细列表
     */
    private List<StockCheckItemVO> items;
}
