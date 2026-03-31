package com.fmc.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.finance.entity.Payable;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 应付账款Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface PayableMapper extends BaseMapper<Payable> {

    /**
     * 分页查询应付账款
     *
     * @param page       分页对象
     * @param supplierId 供应商ID
     * @param status     状态
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param keyword    关键词
     * @return 分页结果
     */
    IPage<Payable> selectPayablePage(Page<Payable> page,
                                     @Param("supplierId") Long supplierId,
                                     @Param("status") Integer status,
                                     @Param("startDate") String startDate,
                                     @Param("endDate") String endDate,
                                     @Param("keyword") String keyword);

    /**
     * 根据入库单ID查询应付账款
     *
     * @param inboundId 入库单ID
     * @return 应付账款
     */
    Payable selectByInboundId(@Param("inboundId") Long inboundId);

    /**
     * 查询供应商应付汇总
     *
     * @param supplierId 供应商ID
     * @return 汇总金额
     */
    BigDecimal selectTotalPayableBySupplierId(@Param("supplierId") Long supplierId);

    /**
     * 查询供应商已付金额汇总
     *
     * @param supplierId 供应商ID
     * @return 已付金额
     */
    BigDecimal selectTotalPaidBySupplierId(@Param("supplierId") Long supplierId);

    /**
     * 查询供应商逾期金额
     *
     * @param supplierId 供应商ID
     * @return 逾期金额
     */
    BigDecimal selectOverdueAmountBySupplierId(@Param("supplierId") Long supplierId);

    /**
     * 查询所有未结清的应付账款（用于逾期检查）
     *
     * @return 应付账款列表
     */
    List<Payable> selectUnsettledPayables();
}
