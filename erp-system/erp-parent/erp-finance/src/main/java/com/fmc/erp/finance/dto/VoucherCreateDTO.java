package com.fmc.erp.finance.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 凭证创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VoucherCreateDTO {

    @NotNull(message = "凭证类型不能为空")
    private Integer voucherType;

    @NotNull(message = "凭证日期不能为空")
    private String voucherDate;

    private String sourceType;

    private Long sourceId;

    private String sourceNo;

    private String description;

    @NotEmpty(message = "凭证分录不能为空")
    @Valid
    private List<VoucherEntryDTO> entries;
}
