package com.fmc.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.finance.entity.Receivable;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 应收账款Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface ReceivableMapper extends BaseMapper<Receivable> {

    /**
     * 分页查询应收账款
     *
     * @param page         分页对象
     * @param customerId   客户ID
     * @param status       状态
     * @param startDate    开始日期
     * @param endDate      结束日期
     * @param keyword      关键词
     * @param overdueStatus 逾期状态
     * @return 分页结果
     */
    IPage<Receivable> selectReceivablePage(Page<Receivable> page,
                                           @Param("customerId") Long customerId,
                                           @Param("status") Integer status,
                                           @Param("startDate") String startDate,
                                           @Param("endDate") String endDate,
                                           @Param("keyword") String keyword,
                                           @Param("overdueStatus") Integer overdueStatus);

    /**
     * 查询逾期应收账款
     *
     * @param page       分页对象
     * @param overdueDays 最小逾期天数
     * @param customerId 客户ID
     * @return 分页结果
     */
    IPage<Receivable> selectOverdueReceivables(Page<Receivable> page,
                                               @Param("overdueDays") Integer overdueDays,
                                               @Param("customerId") Long customerId);

    /**
     * 根据订单ID查询应收账款
     *
     * @param orderId 订单ID
     * @return 应收账款
     */
    Receivable selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 查询客户应收汇总
     *
     * @param customerId 客户ID
     * @return 汇总金额
     */
    BigDecimal selectTotalReceivableByCustomerId(@Param("customerId") Long customerId);

    /**
     * 查询客户已收金额汇总
     *
     * @param customerId 客户ID
     * @return 已收金额
     */
    BigDecimal selectTotalReceivedByCustomerId(@Param("customerId") Long customerId);

    /**
     * 查询客户逾期金额
     *
     * @param customerId 客户ID
     * @return 逾期金额
     */
    BigDecimal selectOverdueAmountByCustomerId(@Param("customerId") Long customerId);

    /**
     * 查询所有未结清的应收账款（用于逾期检查）
     *
     * @return 应收账款列表
     */
    List<Receivable> selectUnsettledReceivables();
}
