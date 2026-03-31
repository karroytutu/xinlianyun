package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 价格协议主表实体
 * <p>
 * 对应数据库表：ord_price_agreement
 * 用于管理客户价格协议信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_price_agreement")
public class OrdPriceAgreement extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 协议号，唯一
     */
    private String agreementNo;

    /**
     * 协议名称
     */
    private String agreementName;

    /**
     * 客户ID（关联crm_customer）
     */
    private Long customerId;

    /**
     * 客户名称（冗余）
     */
    private String customerName;

    /**
     * 生效日期
     */
    private LocalDate effectiveDate;

    /**
     * 失效日期
     */
    private LocalDate expiryDate;

    /**
     * 协议状态：1-草稿 2-生效中 3-已过期 4-已禁用
     */
    private Integer agreementStatus;

    /**
     * 商品种类数
     */
    private Integer itemCount;

    /**
     * 协议总金额
     */
    private BigDecimal totalAmount;

    /**
     * 审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝
     */
    private Integer approvalStatus;

    /**
     * 审批人ID
     */
    private Long approvalBy;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 审批备注
     */
    private String approvalRemark;

    /**
     * 备注
     */
    private String remark;
}
