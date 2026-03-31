package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 供应商商品关系实体
 * <p>
 * 对应数据库表：mst_supplier_product
 * 用于管理供应商与商品的供货关系，一个商品可以有多个供应商
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_supplier_product")
public class SupplierProductEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 供货价格
     */
    private BigDecimal supplyPrice;

    /**
     * 最小订货量
     */
    private Integer minOrderQty;

    /**
     * 供货周期（天）
     */
    private Integer leadTime;

    /**
     * 是否主供应商：1-是 0-否
     */
    private Integer isPrimary;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
