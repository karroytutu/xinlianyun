package com.fmc.erp.finance.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.finance.dto.ReceivableAdjustDTO;
import com.fmc.erp.finance.dto.ReceivableCreateDTO;
import com.fmc.erp.finance.dto.ReceivableOffsetDTO;
import com.fmc.erp.finance.dto.ReceivableQueryDTO;
import com.fmc.erp.finance.vo.ReceivableStatisticsVO;
import com.fmc.erp.finance.vo.ReceivableSummaryVO;
import com.fmc.erp.finance.vo.ReceivableVO;

import java.util.List;

/**
 * 应收账款服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IReceivableService {

    /**
     * 分页查询应收账款列表
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<ReceivableVO> pageReceivables(ReceivableQueryDTO dto);

    /**
     * 根据ID查询应收账款详情
     *
     * @param id 应收ID
     * @return 应收VO
     */
    ReceivableVO getReceivableById(Long id);

    /**
     * 根据订单ID查询应收账款
     *
     * @param orderId 订单ID
     * @return 应收VO
     */
    ReceivableVO getReceivableByOrderId(Long orderId);

    /**
     * 创建应收账款（内部接口）
     *
     * @param dto 创建DTO
     * @return 应收VO
     */
    ReceivableVO createReceivable(ReceivableCreateDTO dto);

    /**
     * 批量创建应收账款
     *
     * @param dtoList 创建DTO列表
     * @return 应收VO列表
     */
    List<ReceivableVO> batchCreateReceivables(List<ReceivableCreateDTO> dtoList);

    /**
     * 调整应收账款金额
     *
     * @param id  应收ID
     * @param dto 调整DTO
     */
    void adjustReceivable(Long id, ReceivableAdjustDTO dto);

    /**
     * 冲抵应收账款（退货冲抵）
     *
     * @param id  应收ID
     * @param dto 冲抵DTO
     */
    void offsetReceivable(Long id, ReceivableOffsetDTO dto);

    /**
     * 查询逾期应收账款
     *
     * @param page       页码
     * @param size       每页条数
     * @param overdueDays 最小逾期天数
     * @param customerId 客户ID
     * @return 分页结果
     */
    PageResult<ReceivableVO> getOverdueReceivables(Integer page, Integer size, Integer overdueDays, Long customerId);

    /**
     * 查询应收账款统计
     *
     * @param customerId 客户ID
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @return 统计VO
     */
    ReceivableStatisticsVO getReceivableStatistics(Long customerId, String startDate, String endDate);

    /**
     * 查询客户应收汇总
     *
     * @param customerId 客户ID
     * @return 汇总VO
     */
    ReceivableSummaryVO getCustomerReceivableSummary(Long customerId);

    /**
     * 检查应收账款是否存在
     *
     * @param orderId 订单ID
     * @return true-存在
     */
    boolean existsByOrderId(Long orderId);

    /**
     * 执行逾期检查
     */
    void checkOverdueReceivables();
}
