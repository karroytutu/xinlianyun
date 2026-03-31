package com.fmc.erp.basics.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 仓库VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class WarehouseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    private Long id;

    /**
     * 仓库编码
     */
    private String warehouseCode;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 仓库类型：1-普通仓 2-冷藏仓 3-恒温仓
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
     * 负责人姓名
     */
    private String managerName;

    /**
     * 负责人电话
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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
