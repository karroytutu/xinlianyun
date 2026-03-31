package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 出库单明细实体
 * <p>
 * 对应数据库表：wms_outbound_item
 * 用于管理出库单SKU级别明细信息，支持批次出库
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_outbound_item")
public class WmsOutboundItemEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 出库单ID
     */
    private Long outboundId;

    /**
     * 出库单号（冗余字段）
     */
    private String outboundNo;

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
     * 单位
     */
    private String unit;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 需求数量
     */
    private BigDecimal quantity;

    /**
     * 已拣货数量
     */
    private BigDecimal pickedQty;

    /**
     * 已发货数量
     */
    private BigDecimal shippedQty;

    /**
     * 拣货库位编码
     */
    private String locationCode;

    /**
     * 备注
     */
    private String remark;
}
