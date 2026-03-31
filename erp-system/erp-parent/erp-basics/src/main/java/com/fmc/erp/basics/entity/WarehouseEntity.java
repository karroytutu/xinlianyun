package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 仓库实体
 * <p>
 * 对应数据库表：mst_warehouse
 * 用于管理仓库主数据信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_warehouse")
public class WarehouseEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库编码
     */
    private String warehouseCode;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 仓库类型
     */
    private Integer warehouseType;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String district;

    /**
     * 仓库管理员ID
     */
    private Long managerId;

    /**
     * 管理员姓名
     */
    private String managerName;

    /**
     * 管理员电话
     */
    private String managerPhone;

    /**
     * 容量（件）
     */
    private Integer capacity;

    /**
     * 面积（平方米）
     */
    private BigDecimal area;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
