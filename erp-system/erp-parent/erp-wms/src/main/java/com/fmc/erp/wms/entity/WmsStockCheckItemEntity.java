package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存盘点明细实体
 * <p>
 * 对应数据库表：wms_stock_check_item
 * 用于管理每个SKU的盘点信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_stock_check_item")
public class WmsStockCheckItemEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 盘点单ID
     */
    private Long checkId;

    /**
     * 盘点单号（冗余字段）
     */
    private String checkNo;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU编码（冗余字段）
     */
    private String skuCode;

    /**
     * SKU名称（冗余字段）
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
     * 盘点人ID
     */
    private Long checkedBy;

    /**
     * 备注
     */
    private String remark;
}
