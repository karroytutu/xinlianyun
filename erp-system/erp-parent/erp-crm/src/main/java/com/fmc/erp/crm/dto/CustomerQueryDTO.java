package com.fmc.erp.crm.dto;

import com.fmc.erp.common.domain.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 客户查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 客户编码（精确查询）
     */
    private String customerCode;

    /**
     * 客户名称（模糊查询）
     */
    private String customerName;

    /**
     * 客户类型：1-超市 2-便利店 3-二批商 4-KA客户
     */
    private Integer customerType;

    /**
     * 状态：1-潜在 2-正式 3-停用 4-黑名单
     */
    private Integer status;

    /**
     * 负责销售员ID
     */
    private Long salespersonId;

    /**
     * 城市
     */
    private String city;
}
