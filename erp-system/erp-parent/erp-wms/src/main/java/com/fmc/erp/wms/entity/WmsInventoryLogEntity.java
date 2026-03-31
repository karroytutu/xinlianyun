package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存变动日志实体
 * <p>
 * 对应数据库表：wms_inventory_log
 * 用于记录所有库存变动操作，用于追溯和审计
 * 注意：此实体不继承 BaseEntity，只有 id, created_at, created_by 三个公共字段
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@TableName("wms_inventory_log")
public class WmsInventoryLogEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID，使用Snowflake算法生成
     */
    @TableId(type = IdType.ASSIGN_ID)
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
     * 批次号
     */
    private String batchNo;

    /**
     * 变动类型：1-入库 2-出库 3-预留 4-释放 5-冻结 6-解冻 7-调整 8-盘点
     */
    private Integer changeType;

    /**
     * 变动数量（正数为增加，负数为减少）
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
     * 来源类型（INBOUND/OUTBOUND/ORDER等）
     */
    private String sourceType;

    /**
     * 来源单据ID
     */
    private Long sourceId;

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

    /**
     * 创建人ID
     */
    private Long createdBy;
}
