package com.fmc.erp.crm.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 拜访统计VO
 * <p>
 * 用于展示拜访统计数据
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VisitStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 维度ID（销售员ID或客户ID）
     */
    private Long dimensionId;

    /**
     * 维度名称（销售员姓名或客户名称）
     */
    private String dimensionName;

    /**
     * 总拜访次数
     */
    private Integer totalVisits;

    /**
     * 本月拜访次数
     */
    private Integer thisMonthVisits;

    /**
     * 本周拜访次数
     */
    private Integer thisWeekVisits;

    /**
     * 平均拜访时长（分钟）
     */
    private BigDecimal avgDuration;

    /**
     * 拜访类型分布
     */
    private Map<String, Integer> visitTypeDistribution;

    /**
     * 拜访目的分布
     */
    private Map<String, Integer> visitPurposeDistribution;
}
