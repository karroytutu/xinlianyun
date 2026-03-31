package com.fmc.erp.finance.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 凭证详情VO（含分录列表）
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VoucherDetailVO extends VoucherVO {

    private List<VoucherEntryVO> entries;
}
