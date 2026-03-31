package com.fmc.erp.basics.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 仓库详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WarehouseDetailVO extends WarehouseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库区列表
     */
    private List<WarehouseZoneVO> zones;
}
