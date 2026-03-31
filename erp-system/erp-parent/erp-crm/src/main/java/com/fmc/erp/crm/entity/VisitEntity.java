package com.fmc.erp.crm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 拜访记录实体
 * <p>
 * 对应数据库表：crm_visit
 * 用于管理销售人员拜访客户的记录
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_visit")
public class VisitEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余）
     */
    private String customerName;

    /**
     * 拜访人ID（销售员）
     */
    private Long salespersonId;

    /**
     * 拜访人姓名（冗余）
     */
    private String salespersonName;

    /**
     * 拜访类型：1-上门拜访 2-电话沟通 3-微信沟通
     */
    private Integer visitType;

    /**
     * 拜访时间
     */
    private LocalDateTime visitTime;

    /**
     * 拜访时长（分钟）
     */
    private Integer visitDuration;

    /**
     * 拜访目的：1-日常维护 2-新品推广 3-问题跟进 4-收款 5-其他
     */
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
    private String location;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 备注
     */
    private String remark;
}
