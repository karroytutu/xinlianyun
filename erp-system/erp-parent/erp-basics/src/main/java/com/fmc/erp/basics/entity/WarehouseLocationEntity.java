package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 仓库库位实体
 * <p>
 * 对应数据库表：mst_warehouse_location
 * 用于管理仓库的库位信息，一个库区可以有多个库位
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_warehouse_location")
public class WarehouseLocationEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 库位编码
     */
    private String locationCode;

    /**
     * 库位名称
     */
    private String locationName;

    /**
     * 所属仓库ID
     */
    private Long warehouseId;

    /**
     * 所属库区ID
     */
    private Long zoneId;

    /**
     * 行号
     */
    private String rowNo;

    /**
     * 列号
     */
    private String columnNo;

    /**
     * 层号
     */
    private String layerNo;

    /**
     * 库位类型：1-普通 2-大件 3-拣选 4-地堆
     */
    private Integer locationType;

    /**
     * 最大承重（kg）
     */
    private BigDecimal maxWeight;

    /**
     * 最大容积（立方米）
     */
    private BigDecimal maxVolume;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 当前存放商品ID
     */
    private Long currentProductId;

    /**
     * 备注
     */
    private String remark;
}
