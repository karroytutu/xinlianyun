package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 仓库库区实体
 * <p>
 * 对应数据库表：mst_warehouse_zone
 * 用于管理仓库的库区划分，一个仓库可以有多个库区
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_warehouse_zone")
public class WarehouseZoneEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 库区编码
     */
    private String zoneCode;

    /**
     * 库区名称
     */
    private String zoneName;

    /**
     * 所属仓库ID
     */
    private Long warehouseId;

    /**
     * 库区类型：1-存储区 2-拣货区 3-收货区 4-发货区 5-退货区
     */
    private Integer zoneType;

    /**
     * 面积（平方米）
     */
    private BigDecimal area;

    /**
     * 容量（件）
     */
    private Integer capacity;

    /**
     * 最低温度
     */
    private BigDecimal temperatureMin;

    /**
     * 最高温度
     */
    private BigDecimal temperatureMax;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
