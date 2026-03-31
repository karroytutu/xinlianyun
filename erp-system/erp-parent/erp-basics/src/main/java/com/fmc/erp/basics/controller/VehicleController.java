package com.fmc.erp.basics.controller;

import com.fmc.erp.basics.dto.VehicleCreateDTO;
import com.fmc.erp.basics.dto.VehicleQueryDTO;
import com.fmc.erp.basics.dto.VehicleUpdateDTO;
import com.fmc.erp.basics.service.IVehicleService;
import com.fmc.erp.basics.vo.VehicleVO;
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

/**
 * 车辆控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/basics/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final IVehicleService vehicleService;

    /**
     * 分页查询车辆列表
     *
     * @param queryDTO 查询条件
     * @return 车辆分页列表
     */
    @GetMapping
    @RequirePermission("basics:vehicle:list")
    public Result<PageResult<VehicleVO>> pageVehicles(VehicleQueryDTO queryDTO) {
        log.info("分页查询车辆列表请求，page: {}, size: {}", queryDTO.getPage(), queryDTO.getSize());
        PageResult<VehicleVO> pageResult = vehicleService.pageVehicles(queryDTO);
        return Result.success("查询成功", pageResult);
    }

    /**
     * 根据ID查询车辆
     *
     * @param id 车辆ID
     * @return 车辆详情
     */
    @GetMapping("/{id}")
    @RequirePermission("basics:vehicle:query")
    public Result<VehicleVO> getVehicleById(@PathVariable Long id) {
        log.info("查询车辆详情请求，id: {}", id);
        VehicleVO vehicle = vehicleService.getVehicleById(id);
        return Result.success("查询成功", vehicle);
    }

    /**
     * 创建车辆
     *
     * @param dto 车辆创建DTO
     * @return 创建后的车辆信息
     */
    @PostMapping
    @RequirePermission("basics:vehicle:create")
    @OperationLog(module = "车辆管理", operation = "创建车辆", logParams = true)
    public Result<VehicleVO> createVehicle(@Valid @RequestBody VehicleCreateDTO dto) {
        log.info("创建车辆请求，plateNumber: {}", dto.getPlateNumber());
        VehicleVO vehicle = vehicleService.createVehicle(dto);
        return Result.success("创建成功", vehicle);
    }

    /**
     * 更新车辆
     *
     * @param id  车辆ID
     * @param dto 车辆更新DTO
     * @return 更新后的车辆信息
     */
    @PutMapping("/{id}")
    @RequirePermission("basics:vehicle:update")
    @OperationLog(module = "车辆管理", operation = "更新车辆", logParams = true)
    public Result<VehicleVO> updateVehicle(@PathVariable Long id, @Valid @RequestBody VehicleUpdateDTO dto) {
        log.info("更新车辆请求，id: {}", id);
        dto.setId(id);
        VehicleVO vehicle = vehicleService.updateVehicle(dto);
        return Result.success("更新成功", vehicle);
    }

    /**
     * 删除车辆
     *
     * @param id 车辆ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("basics:vehicle:delete")
    @OperationLog(module = "车辆管理", operation = "删除车辆")
    public Result<Void> deleteVehicle(@PathVariable Long id) {
        log.info("删除车辆请求，id: {}", id);
        vehicleService.deleteVehicle(id);
        return Result.success("删除成功", null);
    }

    /**
     * 切换车辆状态
     *
     * @param id     车辆ID
     * @param status 状态
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @RequirePermission("basics:vehicle:update")
    @OperationLog(module = "车辆管理", operation = "切换车辆状态")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("切换车辆状态请求，id: {}, status: {}", id, status);
        vehicleService.toggleStatus(id, status);
        return Result.success("操作成功", null);
    }
}
