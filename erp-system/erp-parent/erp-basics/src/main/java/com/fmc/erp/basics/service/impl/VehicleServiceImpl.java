package com.fmc.erp.basics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fmc.erp.basics.constant.BasicsErrorCode;
import com.fmc.erp.basics.dto.VehicleCreateDTO;
import com.fmc.erp.basics.dto.VehicleQueryDTO;
import com.fmc.erp.basics.dto.VehicleUpdateDTO;
import com.fmc.erp.basics.entity.VehicleEntity;
import com.fmc.erp.basics.entity.WarehouseEntity;
import com.fmc.erp.basics.mapper.VehicleMapper;
import com.fmc.erp.basics.mapper.WarehouseMapper;
import com.fmc.erp.basics.service.IVehicleService;
import com.fmc.erp.basics.vo.VehicleVO;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 车辆服务实现类
 * <p>
 * 提供配送车辆的完整管理功能实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements IVehicleService {

    private final VehicleMapper vehicleMapper;
    private final WarehouseMapper warehouseMapper;

    @Override
    public PageResult<VehicleVO> pageVehicles(VehicleQueryDTO queryDTO) {
        log.info("分页查询车辆列表: {}", queryDTO);

        LambdaQueryWrapper<VehicleEntity> wrapper = Wrappers.lambdaQuery();

        if (StringUtils.hasText(queryDTO.getVehicleCode())) {
            wrapper.eq(VehicleEntity::getVehicleCode, queryDTO.getVehicleCode());
        }
        if (StringUtils.hasText(queryDTO.getPlateNumber())) {
            wrapper.eq(VehicleEntity::getPlateNumber, queryDTO.getPlateNumber());
        }
        if (queryDTO.getVehicleType() != null) {
            wrapper.eq(VehicleEntity::getVehicleType, queryDTO.getVehicleType());
        }
        if (queryDTO.getWarehouseId() != null) {
            wrapper.eq(VehicleEntity::getWarehouseId, queryDTO.getWarehouseId());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(VehicleEntity::getStatus, queryDTO.getStatus());
        }
        wrapper.orderByDesc(VehicleEntity::getCreatedAt);

        var page = vehicleMapper.selectPage(queryDTO.toPage(), wrapper);
        List<VehicleVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, page.getTotal(), page.getSize(), page.getCurrent());
    }

    @Override
    public VehicleVO getVehicleById(Long id) {
        log.info("查询车辆详情: id={}", id);

        VehicleEntity entity = vehicleMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.VEHICLE_NOT_FOUND, BasicsErrorCode.MSG_VEHICLE_NOT_FOUND);
        }

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VehicleVO createVehicle(VehicleCreateDTO dto) {
        log.info("创建车辆: {}", dto);

        // 校验车辆编码唯一性
        VehicleEntity existByCode = vehicleMapper.selectOne(
                Wrappers.<VehicleEntity>lambdaQuery()
                        .eq(VehicleEntity::getVehicleCode, dto.getVehicleCode())
        );
        if (existByCode != null) {
            throw new BizException(BasicsErrorCode.VEHICLE_CODE_EXISTS, BasicsErrorCode.MSG_VEHICLE_CODE_EXISTS);
        }

        // 校验车牌号唯一性
        VehicleEntity existByPlate = vehicleMapper.selectOne(
                Wrappers.<VehicleEntity>lambdaQuery()
                        .eq(VehicleEntity::getPlateNumber, dto.getPlateNumber())
        );
        if (existByPlate != null) {
            throw new BizException(BasicsErrorCode.VEHICLE_PLATE_EXISTS, BasicsErrorCode.MSG_VEHICLE_PLATE_EXISTS);
        }

        VehicleEntity entity = new VehicleEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        if (entity.getVehicleType() == null) {
            entity.setVehicleType(1);
        }

        // 如果指定了仓库，查询并冗余仓库名称
        if (dto.getWarehouseId() != null) {
            WarehouseEntity warehouse = warehouseMapper.selectById(dto.getWarehouseId());
            if (warehouse == null) {
                throw new BizException(BasicsErrorCode.WAREHOUSE_NOT_FOUND, BasicsErrorCode.MSG_WAREHOUSE_NOT_FOUND);
            }
            entity.setWarehouseName(warehouse.getWarehouseName());
        }

        vehicleMapper.insert(entity);
        log.info("创建车辆成功: id={}", entity.getId());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VehicleVO updateVehicle(VehicleUpdateDTO dto) {
        log.info("更新车辆: {}", dto);

        VehicleEntity entity = vehicleMapper.selectById(dto.getId());
        if (entity == null) {
            throw new BizException(BasicsErrorCode.VEHICLE_NOT_FOUND, BasicsErrorCode.MSG_VEHICLE_NOT_FOUND);
        }

        // 如果更新了车牌号，校验唯一性（排除自身）
        if (StringUtils.hasText(dto.getPlateNumber()) && !dto.getPlateNumber().equals(entity.getPlateNumber())) {
            VehicleEntity existByPlate = vehicleMapper.selectOne(
                    Wrappers.<VehicleEntity>lambdaQuery()
                            .eq(VehicleEntity::getPlateNumber, dto.getPlateNumber())
                            .ne(VehicleEntity::getId, dto.getId())
            );
            if (existByPlate != null) {
                throw new BizException(BasicsErrorCode.VEHICLE_PLATE_EXISTS, BasicsErrorCode.MSG_VEHICLE_PLATE_EXISTS);
            }
        }

        // 如果更新了仓库ID，重新冗余仓库名称
        if (dto.getWarehouseId() != null && !dto.getWarehouseId().equals(entity.getWarehouseId())) {
            WarehouseEntity warehouse = warehouseMapper.selectById(dto.getWarehouseId());
            if (warehouse == null) {
                throw new BizException(BasicsErrorCode.WAREHOUSE_NOT_FOUND, BasicsErrorCode.MSG_WAREHOUSE_NOT_FOUND);
            }
            entity.setWarehouseName(warehouse.getWarehouseName());
        }

        BeanUtils.copyProperties(dto, entity);
        vehicleMapper.updateById(entity);
        log.info("更新车辆成功: id={}", dto.getId());

        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteVehicle(Long id) {
        log.info("删除车辆: id={}", id);

        VehicleEntity entity = vehicleMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.VEHICLE_NOT_FOUND, BasicsErrorCode.MSG_VEHICLE_NOT_FOUND);
        }

        vehicleMapper.deleteById(id);
        log.info("删除车辆成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        log.info("切换车辆状态: id={}, status={}", id, status);

        VehicleEntity entity = vehicleMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.VEHICLE_NOT_FOUND, BasicsErrorCode.MSG_VEHICLE_NOT_FOUND);
        }

        entity.setStatus(status);
        vehicleMapper.updateById(entity);
        log.info("切换车辆状态成功: id={}, status={}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignDriver(Long id, String driverName, String driverPhone) {
        log.info("分配司机: id={}, driverName={}", id, driverName);

        VehicleEntity entity = vehicleMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.VEHICLE_NOT_FOUND, BasicsErrorCode.MSG_VEHICLE_NOT_FOUND);
        }

        entity.setDriverName(driverName);
        entity.setDriverPhone(driverPhone);
        vehicleMapper.updateById(entity);
        log.info("分配司机成功: id={}", id);
    }

    /**
     * 转换为VO对象
     *
     * @param entity 实体对象
     * @return VO对象
     */
    private VehicleVO convertToVO(VehicleEntity entity) {
        VehicleVO vo = new VehicleVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
