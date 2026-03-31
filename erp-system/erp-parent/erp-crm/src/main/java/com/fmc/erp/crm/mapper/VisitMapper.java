package com.fmc.erp.crm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.crm.entity.VisitEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 拜访记录Mapper接口
 * <p>
 * 提供拜访记录数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface VisitMapper extends BaseMapper<VisitEntity> {

    /**
     * 根据客户ID查询拜访记录列表
     *
     * @param customerId 客户ID
     * @param limit      限制数量
     * @return 拜访记录列表
     */
    @Select("SELECT * FROM crm_visit WHERE customer_id = #{customerId} AND is_deleted = 0 ORDER BY visit_time DESC LIMIT #{limit}")
    List<VisitEntity> selectByCustomerId(@Param("customerId") Long customerId, @Param("limit") Integer limit);

    /**
     * 根据销售员ID查询拜访记录列表
     *
     * @param salespersonId 销售员ID
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @return 拜访记录列表
     */
    List<VisitEntity> selectBySalespersonId(@Param("salespersonId") Long salespersonId,
                                            @Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime);

    /**
     * 统计客户的拜访次数
     *
     * @param customerId 客户ID
     * @return 拜访次数
     */
    @Select("SELECT COUNT(*) FROM crm_visit WHERE customer_id = #{customerId} AND is_deleted = 0")
    int countByCustomerId(@Param("customerId") Long customerId);

    /**
     * 统计销售员的拜访次数
     *
     * @param salespersonId 销售员ID
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @return 拜访次数
     */
    int countBySalespersonId(@Param("salespersonId") Long salespersonId,
                             @Param("startTime") LocalDateTime startTime,
                             @Param("endTime") LocalDateTime endTime);
}
