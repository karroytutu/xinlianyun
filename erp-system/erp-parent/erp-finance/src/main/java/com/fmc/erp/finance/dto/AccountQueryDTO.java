package com.fmc.erp.finance.dto;

import lombok.Data;

/**
 * 账户查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AccountQueryDTO {

    private Integer accountType;

    private Integer status;

    private String keyword;

    private Integer page = 1;

    private Integer size = 10;
}
