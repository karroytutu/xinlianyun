package com.fmc.erp.crm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.crm.entity.ComplaintEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 投诉建议Mapper接口
 * <p>
 * 提供投诉建议数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface ComplaintMapper extends BaseMapper<ComplaintEntity> {

    /**
     * 根据投诉单号查询投诉记录
     *
     * @param complaintNo 投诉单号
     * @return 投诉记录实体
     */
    @Select("SELECT * FROM crm_complaint WHERE complaint_no = #{complaintNo} AND is_deleted = 0")
    ComplaintEntity selectByComplaintNo(@Param("complaintNo") String complaintNo);

    /**
     * 根据客户ID查询投诉记录列表
     *
     * @param customerId 客户ID
     * @param limit      限制数量
     * @return 投诉记录列表
     */
    @Select("SELECT * FROM crm_complaint WHERE customer_id = #{customerId} AND is_deleted = 0 ORDER BY created_at DESC LIMIT #{limit}")
    List<ComplaintEntity> selectByCustomerId(@Param("customerId") Long customerId, @Param("limit") Integer limit);

    /**
     * 检查投诉单号是否存在
     *
     * @param complaintNo 投诉单号
     * @return true-存在，false-不存在
     */
    @Select("SELECT COUNT(*) > 0 FROM crm_complaint WHERE complaint_no = #{complaintNo} AND is_deleted = 0")
    boolean existsByComplaintNo(@Param("complaintNo") String complaintNo);

    /**
     * 统计客户的投诉数量
     *
     * @param customerId 客户ID
     * @return 投诉数量
     */
    @Select("SELECT COUNT(*) FROM crm_complaint WHERE customer_id = #{customerId} AND is_deleted = 0")
    int countByCustomerId(@Param("customerId") Long customerId);

    /**
     * 统计客户的待处理投诉数量
     *
     * @param customerId 客户ID
     * @return 待处理投诉数量
     */
    @Select("SELECT COUNT(*) FROM crm_complaint WHERE customer_id = #{customerId} AND status IN (1, 2) AND is_deleted = 0")
    int countPendingByCustomerId(@Param("customerId") Long customerId);
}
