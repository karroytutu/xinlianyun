package com.fmc.erp.crm.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拜访记录创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VisitCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    /**
     * 客户名称
     */
    @Size(max = 200, message = "客户名称不能超过200个字符")
    private String customerName;

    /**
     * 拜访人ID（销售员）
     */
    @NotNull(message = "拜访人ID不能为空")
    private Long salespersonId;

    /**
     * 拜访人姓名
     */
    @Size(max = 50, message = "拜访人姓名不能超过50个字符")
    private String salespersonName;

    /**
     * 拜访类型：1-上门拜访 2-电话沟通 3-微信沟通
     */
    @NotNull(message = "拜访类型不能为空")
    private Integer visitType;

    /**
     * 拜访时间
     */
    @NotNull(message = "拜访时间不能为空")
    private LocalDateTime visitTime;

    /**
     * 拜访时长（分钟）
     */
    private Integer visitDuration;

    /**
     * 拜访目的：1-日常维护 2-新品推广 3-问题跟进 4-收款 5-其他
     */
    @NotNull(message = "拜访目的不能为空")
    private Integer visitPurpose;

    /**
     * 拜访内容
     */
    private String content;

    /**
     * 拜访结果
     */
    private String result;

    /**
     * 下一步行动
     */
    @Size(max = 500, message = "下一步行动不能超过500个字符")
    private String nextAction;

    /**
     * 下次计划拜访时间
     */
    private LocalDateTime nextVisitTime;

    /**
     * 拜访照片URL列表（JSON数组）
     */
    private String photos;

    /**
     * 拜访地点/签到位置
     */
    @Size(max = 100, message = "拜访地点不能超过100个字符")
    private String location;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;
}
