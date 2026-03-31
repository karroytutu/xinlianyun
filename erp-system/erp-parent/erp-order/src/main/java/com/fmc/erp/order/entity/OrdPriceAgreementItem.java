package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 价格协议明细实体
 * <p>
 * 对应数据库表：ord_price_agreement_item
 * 用于管理价格协议商品明细信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_price_agreement_item")
public class OrdPriceAgreementItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 协议ID
     */
    private Long agreementId;

    /**
     * 协议号（冗余）
     */
    private String agreementNo;

    /**
     * 行号
     */
    private Integer itemNo;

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
     * 标准价格
     */
    private BigDecimal standardPrice;

    /**
     * 协议价格
     */
    private BigDecimal agreementPrice;

    /**
     * 折扣率（%）
     */
    private BigDecimal discountRate;

    /**
     * 最低价格
     */
    private BigDecimal minPrice;

    /**
     * 备注
     */
    private String remark;
}
