package com.fmc.erp.finance.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.finance.dto.PayableAdjustDTO;
import com.fmc.erp.finance.dto.PayableCreateDTO;
import com.fmc.erp.finance.dto.PayableOffsetDTO;
import com.fmc.erp.finance.dto.PayableQueryDTO;
import com.fmc.erp.finance.vo.PayableStatisticsVO;
import com.fmc.erp.finance.vo.PayableSummaryVO;
import com.fmc.erp.finance.vo.PayableVO;

import java.util.List;

/**
 * 应付账款服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IPayableService {

    /**
     * 分页查询应付账款列表
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<PayableVO> pagePayables(PayableQueryDTO dto);

    /**
     * 根据ID查询应付账款详情
     *
     * @param id 应付ID
     * @return 应付VO
     */
    PayableVO getPayableById(Long id);

    /**
     * 根据入库单ID查询应付账款
     *
     * @param inboundId 入库单ID
     * @return 应付VO
     */
    PayableVO getPayableByInboundId(Long inboundId);

    /**
     * 创建应付账款（内部接口）
     *
     * @param dto 创建DTO
     * @return 应付VO
     */
    PayableVO createPayable(PayableCreateDTO dto);

    /**
     * 调整应付账款金额
     *
     * @param id  应付ID
     * @param dto 调整DTO
     */
    void adjustPayable(Long id, PayableAdjustDTO dto);

    /**
     * 冲抵应付账款（退货冲抵）
     *
     * @param id  应付ID
     * @param dto 冲抵DTO
     */
    void offsetPayable(Long id, PayableOffsetDTO dto);

    /**
     * 查询应付账款统计
     *
     * @param supplierId 供应商ID
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @return 统计VO
     */
    PayableStatisticsVO getPayableStatistics(Long supplierId, String startDate, String endDate);

    /**
     * 查询供应商应付汇总
     *
     * @param supplierId 供应商ID
     * @return 汇总VO
     */
    PayableSummaryVO getSupplierPayableSummary(Long supplierId);

    /**
     * 检查应付账款是否存在
     *
     * @param inboundId 入库单ID
     * @return true-存在
     */
    boolean existsByInboundId(Long inboundId);

    /**
     * 执行逾期检查
     */
    void checkOverduePayables();
}
