package com.fmc.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.finance.entity.SettlementLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 核销日志Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface SettlementLogMapper extends BaseMapper<SettlementLog> {

    /**
     * 分页查询核销日志
     *
     * @param page           分页对象
     * @param settlementType 核销类型
     * @param customerId     客户ID
     * @param supplierId     供应商ID
     * @param startDate      开始日期
     * @param endDate        结束日期
     * @return 分页结果
     */
    IPage<SettlementLog> selectSettlementLogPage(Page<SettlementLog> page,
                                                 @Param("settlementType") Integer settlementType,
                                                 @Param("customerId") Long customerId,
                                                 @Param("supplierId") Long supplierId,
                                                 @Param("startDate") String startDate,
                                                 @Param("endDate") String endDate);

    /**
     * 根据应收ID查询核销日志
     *
     * @param receivableId 应收ID
     * @return 核销日志列表
     */
    List<SettlementLog> selectByReceivableId(@Param("receivableId") Long receivableId);

    /**
     * 根据应付ID查询核销日志
     *
     * @param payableId 应付ID
     * @return 核销日志列表
     */
    List<SettlementLog> selectByPayableId(@Param("payableId") Long payableId);

    /**
     * 根据收款单ID查询核销日志
     *
     * @param receiptId 收款单ID
     * @return 核销日志列表
     */
    List<SettlementLog> selectByReceiptId(@Param("receiptId") Long receiptId);

    /**
     * 根据付款单ID查询核销日志
     *
     * @param paymentId 付款单ID
     * @return 核销日志列表
     */
    List<SettlementLog> selectByPaymentId(@Param("paymentId") Long paymentId);
}
