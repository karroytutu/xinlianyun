package com.fmc.erp.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.order.entity.OrdPriceAgreementItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 价格协议明细Mapper接口
 * <p>
 * 提供价格协议明细数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface PriceAgreementItemMapper extends BaseMapper<OrdPriceAgreementItem> {

}
