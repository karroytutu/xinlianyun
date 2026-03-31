package com.fmc.erp.crm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.crm.entity.ContactEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 联系人Mapper接口
 * <p>
 * 提供联系人数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface ContactMapper extends BaseMapper<ContactEntity> {

    /**
     * 根据客户ID查询联系人列表
     *
     * @param customerId 客户ID
     * @return 联系人列表
     */
    @Select("SELECT * FROM crm_contact WHERE customer_id = #{customerId} AND is_deleted = 0 ORDER BY is_default DESC, created_at DESC")
    List<ContactEntity> selectByCustomerId(@Param("customerId") Long customerId);

    /**
     * 取消客户的默认联系人
     *
     * @param customerId 客户ID
     * @return 影响行数
     */
    @Update("UPDATE crm_contact SET is_default = 0 WHERE customer_id = #{customerId} AND is_default = 1 AND is_deleted = 0")
    int clearDefaultByCustomerId(@Param("customerId") Long customerId);

    /**
     * 设置默认联系人
     *
     * @param contactId 联系人ID
     * @return 影响行数
     */
    @Update("UPDATE crm_contact SET is_default = 1 WHERE id = #{contactId} AND is_deleted = 0")
    int setDefault(@Param("contactId") Long contactId);

    /**
     * 统计客户的联系人数量
     *
     * @param customerId 客户ID
     * @return 联系人数量
     */
    @Select("SELECT COUNT(*) FROM crm_contact WHERE customer_id = #{customerId} AND is_deleted = 0")
    int countByCustomerId(@Param("customerId") Long customerId);
}
