package com.fmc.erp.crm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.crm.entity.CustomerEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

/**
 * 客户Mapper接口
 * <p>
 * 提供客户数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface CustomerMapper extends BaseMapper<CustomerEntity> {

    /**
     * 根据客户编码查询客户
     *
     * @param customerCode 客户编码
     * @return 客户实体
     */
    @Select("SELECT * FROM crm_customer WHERE customer_code = #{customerCode} AND is_deleted = 0")
    CustomerEntity selectByCode(@Param("customerCode") String customerCode);

    /**
     * 检查客户编码是否存在
     *
     * @param customerCode 客户编码
     * @return true-存在，false-不存在
     */
    @Select("SELECT COUNT(*) > 0 FROM crm_customer WHERE customer_code = #{customerCode} AND is_deleted = 0")
    boolean existsByCode(@Param("customerCode") String customerCode);

    /**
     * 扣减信用额度
     *
     * @param customerId 客户ID
     * @param amount     扣减金额
     * @return 影响行数
     */
    int deductCredit(@Param("customerId") Long customerId, @Param("amount") BigDecimal amount);

    /**
     * 释放信用额度
     *
     * @param customerId 客户ID
     * @param amount     释放金额
     * @return 影响行数
     */
    int releaseCredit(@Param("customerId") Long customerId, @Param("amount") BigDecimal amount);

    /**
     * 更新客户订单统计
     *
     * @param customerId  客户ID
     * @param orderCount  订单数增量
     * @param orderAmount 订单金额增量
     * @param orderTime   订单时间
     * @return 影响行数
     */
    int updateOrderStats(@Param("customerId") Long customerId,
                         @Param("orderCount") Integer orderCount,
                         @Param("orderAmount") BigDecimal orderAmount,
                         @Param("orderTime") java.time.LocalDateTime orderTime);

    /**
     * 更新客户收款统计
     *
     * @param customerId    客户ID
     * @param paidAmount    收款金额
     * @param paymentTime   收款时间
     * @return 影响行数
     */
    int updatePaymentStats(@Param("customerId") Long customerId,
                           @Param("paidAmount") BigDecimal paidAmount,
                           @Param("paymentTime") java.time.LocalDateTime paymentTime);
}
