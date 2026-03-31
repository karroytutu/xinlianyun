package com.fmc.erp.basics.service;

import com.fmc.erp.basics.dto.VehicleCreateDTO;
import com.fmc.erp.basics.dto.VehicleQueryDTO;
import com.fmc.erp.basics.dto.VehicleUpdateDTO;
import com.fmc.erp.basics.vo.VehicleVO;
import com.fmc.erp.common.domain.PageResult;

/**
 * 车辆服务接口
 * <p>
 * 提供配送车辆的完整管理功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IVehicleService {

    /**
     * 分页查询车辆列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<VehicleVO> pageVehicles(VehicleQueryDTO queryDTO);

    /**
     * 根据ID查询车辆详情
     *
     * @param id 车辆ID
     * @return 车辆VO
     */
    VehicleVO getVehicleById(Long id);

    /**
     * 创建车辆
     *
     * @param dto 创建参数
     * @return 车辆VO
     */
    VehicleVO createVehicle(VehicleCreateDTO dto);

    /**
     * 更新车辆
     *
     * @param dto 更新参数
     * @return 车辆VO
     */
    VehicleVO updateVehicle(VehicleUpdateDTO dto);

    /**
     * 删除车辆
     *
     * @param id 车辆ID
     */
    void deleteVehicle(Long id);

    /**
     * 切换车辆状态
     *
     * @param id     车辆ID
     * @param status 状态（1-启用 0-禁用）
     */
    void toggleStatus(Long id, Integer status);

    /**
     * 分配司机
     *
     * @param id          车辆ID
     * @param driverName  司机姓名
     * @param driverPhone 司机电话
     */
    void assignDriver(Long id, String driverName, String driverPhone);
}
