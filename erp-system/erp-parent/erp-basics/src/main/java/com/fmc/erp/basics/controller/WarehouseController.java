package com.fmc.erp.basics.controller;

import com.fmc.erp.basics.dto.WarehouseCreateDTO;
import com.fmc.erp.basics.dto.WarehouseLocationCreateDTO;
import com.fmc.erp.basics.dto.WarehouseLocationUpdateDTO;
import com.fmc.erp.basics.dto.WarehouseQueryDTO;
import com.fmc.erp.basics.dto.WarehouseUpdateDTO;
import com.fmc.erp.basics.dto.WarehouseZoneCreateDTO;
import com.fmc.erp.basics.dto.WarehouseZoneUpdateDTO;
import com.fmc.erp.basics.service.IWarehouseService;
import com.fmc.erp.basics.vo.WarehouseDetailVO;
import com.fmc.erp.basics.vo.WarehouseLocationVO;
import com.fmc.erp.basics.vo.WarehouseVO;
import com.fmc.erp.basics.vo.WarehouseZoneDetailVO;
import com.fmc.erp.basics.vo.WarehouseZoneVO;
import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 仓库控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/basics/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final IWarehouseService warehouseService;

    // ==================== 仓库管理 ====================

    /**
     * 分页查询仓库列表
     *
     * @param queryDTO 查询条件
     * @return 仓库分页列表
     */
    @GetMapping
    @RequirePermission("basics:warehouse:list")
    public Result<PageResult<WarehouseVO>> pageWarehouses(WarehouseQueryDTO queryDTO) {
        log.info("分页查询仓库列表请求，page: {}, size: {}", queryDTO.getPage(), queryDTO.getSize());
        PageResult<WarehouseVO> pageResult = warehouseService.pageWarehouses(queryDTO);
        return Result.success("查询成功", pageResult);
    }

    /**
     * 根据ID查询仓库详情
     *
     * @param id 仓库ID
     * @return 仓库详情
     */
    @GetMapping("/{id}")
    @RequirePermission("basics:warehouse:query")
    public Result<WarehouseDetailVO> getWarehouseById(@PathVariable Long id) {
        log.info("查询仓库详情请求，id: {}", id);
        WarehouseDetailVO warehouse = warehouseService.getWarehouseById(id);
        return Result.success("查询成功", warehouse);
    }

    /**
     * 创建仓库
     *
     * @param dto 仓库创建DTO
     * @return 创建后的仓库信息
     */
    @PostMapping
    @RequirePermission("basics:warehouse:create")
    @OperationLog(module = "仓库管理", operation = "创建仓库", logParams = true)
    public Result<WarehouseVO> createWarehouse(@Valid @RequestBody WarehouseCreateDTO dto) {
        log.info("创建仓库请求，warehouseCode: {}", dto.getWarehouseCode());
        WarehouseVO warehouse = warehouseService.createWarehouse(dto);
        return Result.success("创建成功", warehouse);
    }

    /**
     * 更新仓库
     *
     * @param id  仓库ID
     * @param dto 仓库更新DTO
     * @return 更新后的仓库信息
     */
    @PutMapping("/{id}")
    @RequirePermission("basics:warehouse:update")
    @OperationLog(module = "仓库管理", operation = "更新仓库", logParams = true)
    public Result<WarehouseVO> updateWarehouse(@PathVariable Long id, @Valid @RequestBody WarehouseUpdateDTO dto) {
        log.info("更新仓库请求，id: {}", id);
        dto.setId(id);
        WarehouseVO warehouse = warehouseService.updateWarehouse(dto);
        return Result.success("更新成功", warehouse);
    }

    /**
     * 删除仓库
     *
     * @param id 仓库ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("basics:warehouse:delete")
    @OperationLog(module = "仓库管理", operation = "删除仓库")
    public Result<Void> deleteWarehouse(@PathVariable Long id) {
        log.info("删除仓库请求，id: {}", id);
        warehouseService.deleteWarehouse(id);
        return Result.success("删除成功", null);
    }

    /**
     * 切换仓库状态
     *
     * @param id     仓库ID
     * @param status 状态
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @RequirePermission("basics:warehouse:update")
    @OperationLog(module = "仓库管理", operation = "切换仓库状态")
    public Result<Void> toggleWarehouseStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("切换仓库状态请求，id: {}, status: {}", id, status);
        warehouseService.toggleWarehouseStatus(id, status);
        return Result.success("操作成功", null);
    }

    // ==================== 库区管理 ====================

    /**
     * 查询仓库下的库区列表
     *
     * @param warehouseId 仓库ID
     * @return 库区列表
     */
    @GetMapping("/{warehouseId}/zones")
    @RequirePermission("basics:warehouse:query")
    public Result<List<WarehouseZoneVO>> listZonesByWarehouseId(@PathVariable Long warehouseId) {
        log.info("查询仓库库区列表请求，warehouseId: {}", warehouseId);
        List<WarehouseZoneVO> zones = warehouseService.listZonesByWarehouseId(warehouseId);
        return Result.success("查询成功", zones);
    }

    /**
     * 根据ID查询库区详情
     *
     * @param id 库区ID
     * @return 库区详情
     */
    @GetMapping("/zones/{id}")
    @RequirePermission("basics:warehouse:query")
    public Result<WarehouseZoneDetailVO> getZoneById(@PathVariable Long id) {
        log.info("查询库区详情请求，id: {}", id);
        WarehouseZoneDetailVO zone = warehouseService.getZoneById(id);
        return Result.success("查询成功", zone);
    }

    /**
     * 创建库区
     *
     * @param dto 库区创建DTO
     * @return 创建后的库区信息
     */
    @PostMapping("/zones")
    @RequirePermission("basics:warehouse:create")
    @OperationLog(module = "仓库管理", operation = "创建库区", logParams = true)
    public Result<WarehouseZoneVO> createZone(@Valid @RequestBody WarehouseZoneCreateDTO dto) {
        log.info("创建库区请求，zoneCode: {}", dto.getZoneCode());
        WarehouseZoneVO zone = warehouseService.createZone(dto);
        return Result.success("创建成功", zone);
    }

    /**
     * 更新库区
     *
     * @param id  库区ID
     * @param dto 库区更新DTO
     * @return 更新后的库区信息
     */
    @PutMapping("/zones/{id}")
    @RequirePermission("basics:warehouse:update")
    @OperationLog(module = "仓库管理", operation = "更新库区", logParams = true)
    public Result<WarehouseZoneVO> updateZone(@PathVariable Long id, @Valid @RequestBody WarehouseZoneUpdateDTO dto) {
        log.info("更新库区请求，id: {}", id);
        dto.setId(id);
        WarehouseZoneVO zone = warehouseService.updateZone(dto);
        return Result.success("更新成功", zone);
    }

    /**
     * 删除库区
     *
     * @param id 库区ID
     * @return 操作结果
     */
    @DeleteMapping("/zones/{id}")
    @RequirePermission("basics:warehouse:delete")
    @OperationLog(module = "仓库管理", operation = "删除库区")
    public Result<Void> deleteZone(@PathVariable Long id) {
        log.info("删除库区请求，id: {}", id);
        warehouseService.deleteZone(id);
        return Result.success("删除成功", null);
    }

    // ==================== 库位管理 ====================

    /**
     * 查询库区下的库位列表
     *
     * @param zoneId 库区ID
     * @return 库位列表
     */
    @GetMapping("/zones/{zoneId}/locations")
    @RequirePermission("basics:warehouse:query")
    public Result<List<WarehouseLocationVO>> listLocationsByZoneId(@PathVariable Long zoneId) {
        log.info("查询库区库位列表请求，zoneId: {}", zoneId);
        List<WarehouseLocationVO> locations = warehouseService.listLocationsByZoneId(zoneId);
        return Result.success("查询成功", locations);
    }

    /**
     * 根据ID查询库位
     *
     * @param id 库位ID
     * @return 库位详情
     */
    @GetMapping("/locations/{id}")
    @RequirePermission("basics:warehouse:query")
    public Result<WarehouseLocationVO> getLocationById(@PathVariable Long id) {
        log.info("查询库位详情请求，id: {}", id);
        WarehouseLocationVO location = warehouseService.getLocationById(id);
        return Result.success("查询成功", location);
    }

    /**
     * 创建库位
     *
     * @param dto 库位创建DTO
     * @return 创建后的库位信息
     */
    @PostMapping("/locations")
    @RequirePermission("basics:warehouse:create")
    @OperationLog(module = "仓库管理", operation = "创建库位", logParams = true)
    public Result<WarehouseLocationVO> createLocation(@Valid @RequestBody WarehouseLocationCreateDTO dto) {
        log.info("创建库位请求，locationCode: {}", dto.getLocationCode());
        WarehouseLocationVO location = warehouseService.createLocation(dto);
        return Result.success("创建成功", location);
    }

    /**
     * 更新库位
     *
     * @param id  库位ID
     * @param dto 库位更新DTO
     * @return 更新后的库位信息
     */
    @PutMapping("/locations/{id}")
    @RequirePermission("basics:warehouse:update")
    @OperationLog(module = "仓库管理", operation = "更新库位", logParams = true)
    public Result<WarehouseLocationVO> updateLocation(@PathVariable Long id, @Valid @RequestBody WarehouseLocationUpdateDTO dto) {
        log.info("更新库位请求，id: {}", id);
        dto.setId(id);
        WarehouseLocationVO location = warehouseService.updateLocation(dto);
        return Result.success("更新成功", location);
    }

    /**
     * 删除库位
     *
     * @param id 库位ID
     * @return 操作结果
     */
    @DeleteMapping("/locations/{id}")
    @RequirePermission("basics:warehouse:delete")
    @OperationLog(module = "仓库管理", operation = "删除库位")
    public Result<Void> deleteLocation(@PathVariable Long id) {
        log.info("删除库位请求，id: {}", id);
        warehouseService.deleteLocation(id);
        return Result.success("删除成功", null);
    }
}
