package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 销售订单明细实体
 * <p>
 * 对应数据库表：ord_sales_order_item
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_sales_order_item")
public class OrdSalesOrderItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号（冗余）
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
     * 条形码
     */
    private String barcode;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 成本价
     */
    private BigDecimal costPrice;

    /**
     * 最低价
     */
    private BigDecimal minPrice;

    /**
     * 折扣率（%）
     */
    private BigDecimal discountRate;

    /**
     * 折扣金额
     */
    private BigDecimal discountAmount;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 税率（%）
     */
    private BigDecimal taxRate;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 已发货数量
     */
    private BigDecimal deliveredQuantity;

    /**
     * 已退货数量
     */
    private BigDecimal returnedQuantity;

    /**
     * 是否赠品：1-是 0-否
     */
    private Integer isGift;

    /**
     * 关联促销ID
     */
    private Long promotionId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 图片URL（用于C端展示）
     */
    private String imageUrl;
}
