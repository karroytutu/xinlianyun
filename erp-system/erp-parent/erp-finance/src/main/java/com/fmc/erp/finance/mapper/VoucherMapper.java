package com.fmc.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.finance.entity.Voucher;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 凭证Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface VoucherMapper extends BaseMapper<Voucher> {

    /**
     * 分页查询凭证
     *
     * @param page             分页对象
     * @param voucherType      凭证类型
     * @param accountingPeriod 会计期间
     * @param startDate        开始日期
     * @param endDate          结束日期
     * @param status           状态
     * @param keyword          关键词
     * @return 分页结果
     */
    IPage<Voucher> selectVoucherPage(Page<Voucher> page,
                                     @Param("voucherType") Integer voucherType,
                                     @Param("accountingPeriod") String accountingPeriod,
                                     @Param("startDate") String startDate,
                                     @Param("endDate") String endDate,
                                     @Param("status") Integer status,
                                     @Param("keyword") String keyword);

    /**
     * 根据凭证编号查询
     *
     * @param voucherNo 凭证编号
     * @return 凭证
     */
    Voucher selectByVoucherNo(@Param("voucherNo") String voucherNo);

    /**
     * 根据来源单据查询凭证
     *
     * @param sourceType 来源类型
     * @param sourceId   来源ID
     * @return 凭证
     */
    Voucher selectBySource(@Param("sourceType") String sourceType, @Param("sourceId") Long sourceId);
}
