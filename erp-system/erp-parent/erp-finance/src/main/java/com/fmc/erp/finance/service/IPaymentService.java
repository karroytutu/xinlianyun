package com.fmc.erp.finance.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.finance.dto.PaymentCreateDTO;
import com.fmc.erp.finance.dto.PaymentPayDTO;
import com.fmc.erp.finance.dto.PaymentQueryDTO;
import com.fmc.erp.finance.dto.PaymentSettleDTO;
import com.fmc.erp.finance.vo.PaymentVO;

/**
 * 付款单服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IPaymentService {

    /**
     * 分页查询付款单列表
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<PaymentVO> pagePayments(PaymentQueryDTO dto);

    /**
     * 根据ID查询付款单详情
     *
     * @param id 付款单ID
     * @return 付款单VO
     */
    PaymentVO getPaymentById(Long id);

    /**
     * 创建付款单
     *
     * @param dto 创建DTO
     * @return 付款单VO
     */
    PaymentVO createPayment(PaymentCreateDTO dto);

    /**
     * 更新付款单
     *
     * @param id  付款单ID
     * @param dto 创建DTO
     */
    void updatePayment(Long id, PaymentCreateDTO dto);

    /**
     * 删除付款单
     *
     * @param id 付款单ID
     */
    void deletePayment(Long id);

    /**
     * 提交审批
     *
     * @param id 付款单ID
     */
    void submitPayment(Long id);

    /**
     * 审批通过
     *
     * @param id 付款单ID
     */
    void approvePayment(Long id);

    /**
     * 审批驳回
     *
     * @param id 付款单ID
     */
    void rejectPayment(Long id);

    /**
     * 确认付款
     *
     * @param id  付款单ID
     * @param dto 付款DTO
     */
    void payPayment(Long id, PaymentPayDTO dto);

    /**
     * 核销应付账款
     *
     * @param id  付款单ID
     * @param dto 核销DTO
     */
    void settlePayables(Long id, PaymentSettleDTO dto);

    /**
     * 取消付款单
     *
     * @param id 付款单ID
     */
    void cancelPayment(Long id);
}
