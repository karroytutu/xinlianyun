package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存盘点实体
 * <p>
 * 对应数据库表：wms_stock_check
 * 用于管理库存盘点计划和结果
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_stock_check")
public class WmsStockCheckEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 盘点单号
     */
    private String checkNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余字段）
     */
    private String warehouseName;

    /**
     * 盘点类型：1-全盘 2-抽盘 3-循环盘
     */
    private Integer checkType;

    /**
     * 状态：1-待盘点 2-盘点中 3-待审核 4-已完成 5-已取消
     */
    private Integer status;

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
}
