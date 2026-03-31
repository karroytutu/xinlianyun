package com.fmc.erp.finance.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.finance.dto.SettlementQueryDTO;
import com.fmc.erp.finance.vo.SettlementLogVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 核销服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface ISettlementService {

    /**
     * 分页查询核销日志
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<SettlementLogVO> pageSettlementLogs(SettlementQueryDTO dto);

    /**
     * 根据应收ID查询核销日志
     *
     * @param receivableId 应收ID
     * @return 核销日志列表
     */
    List<SettlementLogVO> getSettlementLogsByReceivableId(Long receivableId);

    /**
     * 根据应付ID查询核销日志
     *
     * @param payableId 应付ID
     * @return 核销日志列表
     */
    List<SettlementLogVO> getSettlementLogsByPayableId(Long payableId);

    /**
     * 根据收款单ID查询核销日志
     *
     * @param receiptId 收款单ID
     * @return 核销日志列表
     */
    List<SettlementLogVO> getSettlementLogsByReceiptId(Long receiptId);

    /**
     * 根据付款单ID查询核销日志
     *
     * @param paymentId 付款单ID
     * @return 核销日志列表
     */
    List<SettlementLogVO> getSettlementLogsByPaymentId(Long paymentId);

    /**
     * 记录收款核销日志
     *
     * @param receivableId     应收ID
     * @param receiptId        收款单ID
     * @param settlementAmount 核销金额
     * @param beforeAmount     核销前金额
     * @param afterAmount      核销后金额
     * @param remark           备注
     */
    void recordReceiptSettlement(Long receivableId, Long receiptId, BigDecimal settlementAmount,
                                  BigDecimal beforeAmount, BigDecimal afterAmount, String remark);

    /**
     * 记录付款核销日志
     *
     * @param payableId        应付ID
     * @param paymentId        付款单ID
     * @param settlementAmount 核销金额
     * @param beforeAmount     核销前金额
     * @param afterAmount      核销后金额
     * @param remark           备注
     */
    void recordPaymentSettlement(Long payableId, Long paymentId, BigDecimal settlementAmount,
                                  BigDecimal beforeAmount, BigDecimal afterAmount, String remark);
}
