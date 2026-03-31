package com.fmc.erp.crm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 投诉建议实体
 * <p>
 * 对应数据库表：crm_complaint
 * 用于管理客户投诉和建议记录
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("crm_complaint")
public class ComplaintEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 投诉单号
     */
    private String complaintNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余）
     */
    private String customerName;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 投诉类型：1-投诉 2-建议
     */
    private Integer complaintType;

    /**
     * 投诉分类：1-产品质量 2-配送服务 3-价格问题 4-售后服务 5-其他
     */
    private Integer complaintCategory;

    /**
     * 优先级：1-紧急 2-普通 3-低优先级
     */
    private Integer priority;

    /**
     * 状态：1-待处理 2-处理中 3-已处理 4-已关闭
     */
    private Integer status;

    /**
     * 投诉标题
     */
    private String title;

    /**
     * 投诉/建议内容
     */
    private String content;

    /**
     * 关联订单号
     */
    private String orderNo;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 关联商品ID
     */
    private Long productId;

    /**
     * 关联商品名称
     */
    private String productName;

    /**
     * 附件URL列表（JSON数组）
     */
    private String attachments;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理人姓名
     */
    private String handlerName;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 处理结果
     */
    private String handleResult;

    /**
     * 处理附件URL列表（JSON数组）
     */
    private String handleAttachments;

    /**
     * 满意度评价：1-非常不满意 2-不满意 3-一般 4-满意 5-非常满意
     */
    private Integer satisfaction;

    /**
     * 客户反馈
     */
    private String feedback;

    /**
     * 内部备注
     */
    private String remark;
}
