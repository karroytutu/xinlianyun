package com.fmc.erp.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 投诉处理DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ComplaintHandleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 处理人ID
     */
    @NotNull(message = "处理人ID不能为空")
    private Long handlerId;

    /**
     * 处理人姓名
     */
    @NotBlank(message = "处理人姓名不能为空")
    @Size(max = 50, message = "处理人姓名不能超过50个字符")
    private String handlerName;

    /**
     * 处理结果
     */
    @NotBlank(message = "处理结果不能为空")
    private String handleResult;

    /**
     * 处理附件URL列表（JSON数组）
     */
    private String handleAttachments;
}
