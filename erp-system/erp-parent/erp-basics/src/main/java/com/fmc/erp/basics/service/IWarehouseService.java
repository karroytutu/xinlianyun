package com.fmc.erp.basics.service;

import com.fmc.erp.basics.dto.WarehouseCreateDTO;
import com.fmc.erp.basics.dto.WarehouseLocationCreateDTO;
import com.fmc.erp.basics.dto.WarehouseLocationUpdateDTO;
import com.fmc.erp.basics.dto.WarehouseQueryDTO;
import com.fmc.erp.basics.dto.WarehouseUpdateDTO;
import com.fmc.erp.basics.dto.WarehouseZoneCreateDTO;
import com.fmc.erp.basics.dto.WarehouseZoneUpdateDTO;
import com.fmc.erp.basics.vo.WarehouseDetailVO;
import com.fmc.erp.basics.vo.WarehouseLocationVO;
import com.fmc.erp.basics.vo.WarehouseVO;
import com.fmc.erp.basics.vo.WarehouseZoneDetailVO;
import com.fmc.erp.basics.vo.WarehouseZoneVO;
import com.fmc.erp.common.domain.PageResult;

import java.util.List;

/**
 * 仓库服务接口
 * <p>
 * 提供仓库、库区、库位的完整管理功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IWarehouseService {

    /**
     * 分页查询仓库列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<WarehouseVO> pageWarehouses(WarehouseQueryDTO queryDTO);

    /**
     * 根据ID查询仓库详情
     *
     * @param id 仓库ID
     * @return 仓库详情（包含库区列表）
     */
    WarehouseDetailVO getWarehouseById(Long id);

    /**
     * 创建仓库
     *
     * @param dto 创建参数
     * @return 仓库VO
     */
    WarehouseVO createWarehouse(WarehouseCreateDTO dto);

    /**
     * 更新仓库
     *
     * @param dto 更新参数
     * @return 仓库VO
     */
    WarehouseVO updateWarehouse(WarehouseUpdateDTO dto);

    /**
     * 删除仓库
     *
     * @param id 仓库ID
     */
    void deleteWarehouse(Long id);

    /**
     * 切换仓库状态
     *
     * @param id     仓库ID
     * @param status 状态（1-启用 0-禁用）
     */
    void toggleWarehouseStatus(Long id, Integer status);

    // ==================== 库区管理 ====================

    /**
     * 查询指定仓库下的所有库区
     *
     * @param warehouseId 仓库ID
     * @return 库区列表
     */
    List<WarehouseZoneVO> listZonesByWarehouseId(Long warehouseId);

    /**
     * 根据ID查询库区详情
     *
     * @param id 库区ID
     * @return 库区详情（包含库位列表）
     */
    WarehouseZoneDetailVO getZoneById(Long id);

    /**
     * 创建库区
     *
     * @param dto 创建参数
     * @return 库区VO
     */
    WarehouseZoneVO createZone(WarehouseZoneCreateDTO dto);

    /**
     * 更新库区
     *
     * @param dto 更新参数
     * @return 库区VO
     */
    WarehouseZoneVO updateZone(WarehouseZoneUpdateDTO dto);

    /**
     * 删除库区
     *
     * @param id 库区ID
     */
    void deleteZone(Long id);

    // ==================== 库位管理 ====================

    /**
     * 查询指定库区下的所有库位
     *
     * @param zoneId 库区ID
     * @return 库位列表
     */
    List<WarehouseLocationVO> listLocationsByZoneId(Long zoneId);

    /**
     * 根据ID查询库位详情
     *
     * @param id 库位ID
     * @return 库位VO
     */
    WarehouseLocationVO getLocationById(Long id);

    /**
     * 创建库位
     *
     * @param dto 创建参数
     * @return 库位VO
     */
    WarehouseLocationVO createLocation(WarehouseLocationCreateDTO dto);

    /**
     * 更新库位
     *
     * @param dto 更新参数
     * @return 库位VO
     */
    WarehouseLocationVO updateLocation(WarehouseLocationUpdateDTO dto);

    /**
     * 删除库位
     *
     * @param id 库位ID
     */
    void deleteLocation(Long id);
}
