package com.fmc.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.finance.entity.Payment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 付款单Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface PaymentMapper extends BaseMapper<Payment> {

    /**
     * 分页查询付款单
     *
     * @param page          分页对象
     * @param supplierId    供应商ID
     * @param status        状态
     * @param paymentType   付款类型
     * @param paymentMethod 付款方式
     * @param startDate     开始日期
     * @param endDate       结束日期
     * @param keyword       关键词
     * @return 分页结果
     */
    IPage<Payment> selectPaymentPage(Page<Payment> page,
                                     @Param("supplierId") Long supplierId,
                                     @Param("status") Integer status,
                                     @Param("paymentType") Integer paymentType,
                                     @Param("paymentMethod") Integer paymentMethod,
                                     @Param("startDate") String startDate,
                                     @Param("endDate") String endDate,
                                     @Param("keyword") String keyword);

    /**
     * 根据付款单号查询
     *
     * @param paymentNo 付款单号
     * @return 付款单
     */
    Payment selectByPaymentNo(@Param("paymentNo") String paymentNo);
}
