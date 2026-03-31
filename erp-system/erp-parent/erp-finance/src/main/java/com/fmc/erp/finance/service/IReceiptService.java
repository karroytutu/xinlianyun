package com.fmc.erp.finance.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.finance.dto.ReceiptCreateDTO;
import com.fmc.erp.finance.dto.ReceiptQueryDTO;
import com.fmc.erp.finance.dto.ReceiptSettleDTO;
import com.fmc.erp.finance.vo.ReceiptVO;

/**
 * 收款单服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IReceiptService {

    /**
     * 分页查询收款单列表
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<ReceiptVO> pageReceipts(ReceiptQueryDTO dto);

    /**
     * 根据ID查询收款单详情
     *
     * @param id 收款单ID
     * @return 收款单VO
     */
    ReceiptVO getReceiptById(Long id);

    /**
     * 创建收款单
     *
     * @param dto 创建DTO
     * @return 收款单VO
     */
    ReceiptVO createReceipt(ReceiptCreateDTO dto);

    /**
     * 更新收款单
     *
     * @param id  收款单ID
     * @param dto 创建DTO
     */
    void updateReceipt(Long id, ReceiptCreateDTO dto);

    /**
     * 删除收款单
     *
     * @param id 收款单ID
     */
    void deleteReceipt(Long id);

    /**
     * 审核通过
     *
     * @param id 收款单ID
     */
    void approveReceipt(Long id);

    /**
     * 审核驳回
     *
     * @param id 收款单ID
     */
    void rejectReceipt(Long id);

    /**
     * 核销应收账款
     *
     * @param id  收款单ID
     * @param dto 核销DTO
     */
    void settleReceivables(Long id, ReceiptSettleDTO dto);

    /**
     * 取消收款单
     *
     * @param id 收款单ID
     */
    void cancelReceipt(Long id);
}
