package com.fmc.erp.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 投诉建议创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ComplaintCreateDTO implements Serializable {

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
     * 联系人姓名
     */
    @Size(max = 50, message = "联系人姓名不能超过50个字符")
    private String contactName;

    /**
     * 联系电话
     */
    @Size(max = 20, message = "联系电话不能超过20个字符")
    private String contactPhone;

    /**
     * 投诉类型：1-投诉 2-建议
     */
    @NotNull(message = "投诉类型不能为空")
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
     * 投诉标题
     */
    @NotBlank(message = "投诉标题不能为空")
    @Size(max = 200, message = "投诉标题不能超过200个字符")
    private String title;

    /**
     * 投诉/建议内容
     */
    @NotBlank(message = "投诉内容不能为空")
    private String content;

    /**
     * 关联订单号
     */
    @Size(max = 50, message = "订单号不能超过50个字符")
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
    @Size(max = 200, message = "商品名称不能超过200个字符")
    private String productName;

    /**
     * 附件URL列表（JSON数组）
     */
    private String attachments;
}
