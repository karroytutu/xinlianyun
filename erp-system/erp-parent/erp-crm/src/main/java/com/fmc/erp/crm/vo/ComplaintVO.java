package com.fmc.erp.crm.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 投诉建议VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ComplaintVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 投诉记录ID
     */
    private Long id;

    /**
     * 投诉单号
     */
    private String complaintNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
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
     * 投诉类型名称
     */
    private String complaintTypeName;

    /**
     * 投诉分类：1-产品质量 2-配送服务 3-价格问题 4-售后服务 5-其他
     */
    private Integer complaintCategory;

    /**
     * 投诉分类名称
     */
    private String complaintCategoryName;

    /**
     * 优先级：1-紧急 2-普通 3-低优先级
     */
    private Integer priority;

    /**
     * 优先级名称
     */
    private String priorityName;

    /**
     * 状态：1-待处理 2-处理中 3-已处理 4-已关闭
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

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
     * 满意度评价名称
     */
    private String satisfactionName;

    /**
     * 客户反馈
     */
    private String feedback;

    /**
     * 内部备注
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
