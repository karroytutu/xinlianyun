package com.fmc.erp.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.finance.entity.Account;
import org.apache.ibatis.annotations.Mapper;

/**
 * 财务账户Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface AccountMapper extends BaseMapper<Account> {
}
