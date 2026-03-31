package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 退换货明细实体
 * <p>
 * 对应数据库表：ord_return_order_item
 * 用于管理退换货商品明细信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_return_order_item")
public class OrdReturnOrderItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 退货单ID
     */
    private Long returnOrderId;

    /**
     * 退货单号（冗余）
     */
    private String returnNo;

    /**
     * 行号
     */
    private Integer itemNo;

    /**
     * 原订单明细ID
     */
    private Long originalOrderItemId;

    /**
     * 商品ID（关联mst_product）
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
     * SKU ID（关联mst_product_sku）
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
     * 原购买数量
     */
    private BigDecimal originalQuantity;

    /**
     * 可退数量
     */
    private BigDecimal returnableQuantity;

    /**
     * 申请退货数量
     */
    private BigDecimal returnQuantity;

    /**
     * 实际入库数量
     */
    private BigDecimal receivedQuantity;

    /**
     * 原单价
     */
    private BigDecimal originalUnitPrice;

    /**
     * 退货单价
     */
    private BigDecimal returnUnitPrice;

    /**
     * 退货金额
     */
    private BigDecimal returnAmount;

    /**
     * 退货原因
     */
    private String returnReason;

    /**
     * 备注
     */
    private String remark;
}
