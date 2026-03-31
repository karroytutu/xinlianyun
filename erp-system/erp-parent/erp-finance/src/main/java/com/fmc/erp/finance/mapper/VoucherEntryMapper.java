package com.fmc.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.finance.entity.VoucherEntry;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 凭证分录Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface VoucherEntryMapper extends BaseMapper<VoucherEntry> {

    /**
     * 根据凭证ID查询分录列表
     *
     * @param voucherId 凭证ID
     * @return 分录列表
     */
    List<VoucherEntry> selectByVoucherId(@Param("voucherId") Long voucherId);

    /**
     * 根据凭证ID删除分录
     *
     * @param voucherId 凭证ID
     * @return 删除条数
     */
    int deleteByVoucherId(@Param("voucherId") Long voucherId);
}
