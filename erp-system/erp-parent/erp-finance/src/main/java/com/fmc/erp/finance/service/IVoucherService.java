package com.fmc.erp.finance.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.finance.dto.VoucherCreateDTO;
import com.fmc.erp.finance.dto.VoucherQueryDTO;
import com.fmc.erp.finance.vo.VoucherDetailVO;
import com.fmc.erp.finance.vo.VoucherVO;

import java.util.List;

/**
 * 凭证服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IVoucherService {

    /**
     * 分页查询凭证列表
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<VoucherVO> pageVouchers(VoucherQueryDTO dto);

    /**
     * 根据ID查询凭证详情
     *
     * @param id 凭证ID
     * @return 凭证详情VO
     */
    VoucherDetailVO getVoucherById(Long id);

    /**
     * 根据来源单据查询凭证
     *
     * @param sourceType 来源类型
     * @param sourceId   来源ID
     * @return 凭证VO
     */
    VoucherVO getVoucherBySource(String sourceType, Long sourceId);

    /**
     * 创建凭证
     *
     * @param dto 创建DTO
     * @return 凭证VO
     */
    VoucherVO createVoucher(VoucherCreateDTO dto);

    /**
     * 批量创建凭证
     *
     * @param dtoList 创建DTO列表
     * @return 凭证VO列表
     */
    List<VoucherVO> batchCreateVouchers(List<VoucherCreateDTO> dtoList);

    /**
     * 审核凭证
     *
     * @param id 凭证ID
     */
    void approveVoucher(Long id);

    /**
     * 过账凭证
     *
     * @param id 凭证ID
     */
    void postVoucher(Long id);

    /**
     * 作废凭证
     *
     * @param id     凭证ID
     * @param reason 作废原因
     */
    void voidVoucher(Long id, String reason);

    /**
     * 删除凭证（仅待审核状态）
     *
     * @param id 凭证ID
     */
    void deleteVoucher(Long id);
}
