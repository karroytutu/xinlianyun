package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 入库单明细实体
 * <p>
 * 对应数据库表：wms_inbound_item
 * 用于管理入库单SKU级别明细信息，支持批次管理
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_inbound_item")
public class WmsInboundItemEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    private Long inboundId;

    /**
     * 入库单号（冗余字段）
     */
    private String inboundNo;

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
     * 生产日期
     */
    private LocalDate productionDate;

    /**
     * 有效期至
     */
    private LocalDate expiryDate;

    /**
     * 预期数量
     */
    private BigDecimal expectQty;

    /**
     * 已收货数量
     */
    private BigDecimal receivedQty;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 库位编码
     */
    private String locationCode;

    /**
     * 备注
     */
    private String remark;
}
