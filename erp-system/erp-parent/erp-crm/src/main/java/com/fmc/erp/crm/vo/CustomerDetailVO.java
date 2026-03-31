package com.fmc.erp.crm.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 客户详情VO
 * <p>
 * 客户详情展示用视图对象，包含扩展信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerDetailVO extends CustomerVO {

    private static final long serialVersionUID = 1L;

    /**
     * 省份
     */
    private String province;

    /**
     * 区/县
     */
    private String district;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 传真
     */
    private String fax;

    /**
     * 营业执照号
     */
    private String businessLicense;

    /**
     * 税号
     */
    private String taxNumber;

    /**
     * 开户银行
     */
    private String bankName;

    /**
     * 银行账号
     */
    private String bankAccount;

    /**
     * 累计已付金额
     */
    private BigDecimal totalPaidAmount;

    /**
     * 最后收款时间
     */
    private LocalDateTime lastPaymentTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 创建人姓名
     */
    private String createdByName;

    /**
     * 联系人列表
     */
    private List<ContactVO> contacts;

    /**
     * 最近拜访记录
     */
    private List<VisitVO> recentVisits;

    /**
     * 最近投诉记录
     */
    private List<ComplaintVO> recentComplaints;
}
