package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 采购订单明细实体
 * <p>
 * 对应数据库表：ord_purchase_order_item
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_purchase_order_item")
public class OrdPurchaseOrderItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 采购订单ID
     */
    private Long orderId;

    /**
     * 采购单号（冗余）
     */
    private String orderNo;

    /**
     * 行号
     */
    private Integer itemNo;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品编码（冗余）
     */
    private String productCode;

    /**
     * 商品名称（冗余）
     */
    private String productName;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU编码（冗余）
     */
    private String skuCode;

    /**
     * SKU名称（冗余）
     */
    private String skuName;

    /**
     * 规格描述
     */
    private String spec;

    /**
     * 单位
     */
    private String unit;

    /**
     * 采购数量
     */
    private BigDecimal quantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 税率（%）
     */
    private BigDecimal taxRate;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 已入库数量
     */
    private BigDecimal receivedQuantity;

    /**
     * 备注
     */
    private String remark;
}
