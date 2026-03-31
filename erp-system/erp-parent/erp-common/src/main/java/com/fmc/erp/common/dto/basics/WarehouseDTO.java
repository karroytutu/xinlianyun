package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 仓库信息DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class WarehouseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 仓库ID */
    private Long id;

    /** 仓库编码 */
    private String warehouseCode;

    /** 仓库名称 */
    private String warehouseName;

    /** 仓库类型：1-常温仓 2-冷藏仓 3-冷冻仓 */
    private Integer warehouseType;

    /** 地址 */
    private String address;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 区县 */
    private String district;

    /** 管理员ID */
    private Long managerId;

    /** 管理员姓名 */
    private String managerName;

    /** 管理员电话 */
    private String managerPhone;

    /** 库容量 */
    private Integer capacity;

    /** 面积 */
    private BigDecimal area;

    /** 状态：1-启用 0-禁用 */
    private Integer status;
}
