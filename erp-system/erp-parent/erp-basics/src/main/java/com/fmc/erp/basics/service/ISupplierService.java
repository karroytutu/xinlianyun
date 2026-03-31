package com.fmc.erp.basics.service;

import com.fmc.erp.basics.dto.SupplierCreateDTO;
import com.fmc.erp.basics.dto.SupplierQueryDTO;
import com.fmc.erp.basics.dto.SupplierUpdateDTO;
import com.fmc.erp.basics.vo.SupplierVO;
import com.fmc.erp.common.domain.PageResult;

/**
 * 供应商服务接口
 * <p>
 * 提供供应商的增删改查及状态管理功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface ISupplierService {

    /**
     * 分页查询供应商列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<SupplierVO> pageSuppliers(SupplierQueryDTO queryDTO);

    /**
     * 根据ID查询供应商详情
     *
     * @param id 供应商ID
     * @return 供应商详情
     */
    SupplierVO getSupplierById(Long id);

    /**
     * 创建供应商
     *
     * @param dto 创建DTO
     * @return 供应商VO
     */
    SupplierVO createSupplier(SupplierCreateDTO dto);

    /**
     * 更新供应商
     *
     * @param dto 更新DTO
     * @return 供应商VO
     */
    SupplierVO updateSupplier(SupplierUpdateDTO dto);

    /**
     * 删除供应商
     *
     * @param id 供应商ID
     */
    void deleteSupplier(Long id);

    /**
     * 切换供应商状态
     *
     * @param id     供应商ID
     * @param status 状态：1-启用 0-禁用
     */
    void toggleStatus(Long id, Integer status);
}
