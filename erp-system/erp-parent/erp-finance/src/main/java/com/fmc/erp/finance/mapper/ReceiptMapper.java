package com.fmc.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.finance.entity.Receipt;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 收款单Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface ReceiptMapper extends BaseMapper<Receipt> {

    /**
     * 分页查询收款单
     *
     * @param page          分页对象
     * @param customerId    客户ID
     * @param status        状态
     * @param receiptType   收款类型
     * @param receiptMethod 收款方式
     * @param startDate     开始日期
     * @param endDate       结束日期
     * @param keyword       关键词
     * @return 分页结果
     */
    IPage<Receipt> selectReceiptPage(Page<Receipt> page,
                                     @Param("customerId") Long customerId,
                                     @Param("status") Integer status,
                                     @Param("receiptType") Integer receiptType,
                                     @Param("receiptMethod") Integer receiptMethod,
                                     @Param("startDate") String startDate,
                                     @Param("endDate") String endDate,
                                     @Param("keyword") String keyword);

    /**
     * 根据收款单号查询
     *
     * @param receiptNo 收款单号
     * @return 收款单
     */
    Receipt selectByReceiptNo(@Param("receiptNo") String receiptNo);
}
