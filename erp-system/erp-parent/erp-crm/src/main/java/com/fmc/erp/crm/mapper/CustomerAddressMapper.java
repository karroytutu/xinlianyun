package com.fmc.erp.crm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.crm.entity.CustomerAddressEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 客户收货地址Mapper接口
 * <p>
 * 提供客户收货地址数据访问操作，继承MyBatis-Plus的BaseMapper
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface CustomerAddressMapper extends BaseMapper<CustomerAddressEntity> {

    /**
     * 清除客户的默认地址标记
     *
     * @param customerId 客户ID
     * @return 影响行数
     */
    @Update("UPDATE crm_customer_address SET is_default = 0, updated_at = CURRENT_TIMESTAMP " +
            "WHERE customer_id = #{customerId} AND is_deleted = 0 AND is_default = 1")
    int clearDefaultAddress(@Param("customerId") Long customerId);

    /**
     * 统计客户收货地址数量
     *
     * @param customerId 客户ID
     * @return 地址数量
     */
    int countByCustomerId(@Param("customerId") Long customerId);
}
