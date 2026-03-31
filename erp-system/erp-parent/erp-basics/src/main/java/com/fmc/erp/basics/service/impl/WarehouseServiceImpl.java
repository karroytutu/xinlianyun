package com.fmc.erp.basics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fmc.erp.basics.constant.BasicsErrorCode;
import com.fmc.erp.basics.dto.WarehouseCreateDTO;
import com.fmc.erp.basics.dto.WarehouseLocationCreateDTO;
import com.fmc.erp.basics.dto.WarehouseLocationUpdateDTO;
import com.fmc.erp.basics.dto.WarehouseQueryDTO;
import com.fmc.erp.basics.dto.WarehouseUpdateDTO;
import com.fmc.erp.basics.dto.WarehouseZoneCreateDTO;
import com.fmc.erp.basics.dto.WarehouseZoneUpdateDTO;
import com.fmc.erp.basics.entity.WarehouseEntity;
import com.fmc.erp.basics.entity.WarehouseLocationEntity;
import com.fmc.erp.basics.entity.WarehouseZoneEntity;
import com.fmc.erp.basics.mapper.WarehouseLocationMapper;
import com.fmc.erp.basics.mapper.WarehouseMapper;
import com.fmc.erp.basics.mapper.WarehouseZoneMapper;
import com.fmc.erp.basics.service.IWarehouseService;
import com.fmc.erp.basics.vo.WarehouseDetailVO;
import com.fmc.erp.basics.vo.WarehouseLocationVO;
import com.fmc.erp.basics.vo.WarehouseVO;
import com.fmc.erp.basics.vo.WarehouseZoneDetailVO;
import com.fmc.erp.basics.vo.WarehouseZoneVO;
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
 * 仓库服务实现类
 * <p>
 * 提供仓库、库区、库位的完整管理功能实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WarehouseServiceImpl implements IWarehouseService {

    private final WarehouseMapper warehouseMapper;
    private final WarehouseZoneMapper warehouseZoneMapper;
    private final WarehouseLocationMapper warehouseLocationMapper;

    // ==================== 仓库管理 ====================

    @Override
    public PageResult<WarehouseVO> pageWarehouses(WarehouseQueryDTO queryDTO) {
        log.info("分页查询仓库列表: {}", queryDTO);

        LambdaQueryWrapper<WarehouseEntity> wrapper = Wrappers.lambdaQuery();

        if (StringUtils.hasText(queryDTO.getWarehouseCode())) {
            wrapper.eq(WarehouseEntity::getWarehouseCode, queryDTO.getWarehouseCode());
        }
        if (StringUtils.hasText(queryDTO.getWarehouseName())) {
            wrapper.like(WarehouseEntity::getWarehouseName, queryDTO.getWarehouseName());
        }
        if (queryDTO.getWarehouseType() != null) {
            wrapper.eq(WarehouseEntity::getWarehouseType, queryDTO.getWarehouseType());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(WarehouseEntity::getStatus, queryDTO.getStatus());
        }
        wrapper.orderByDesc(WarehouseEntity::getCreatedAt);

        var page = warehouseMapper.selectPage(queryDTO.toPage(), wrapper);
        List<WarehouseVO> voList = page.getRecords().stream()
                .map(this::convertToWarehouseVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, page.getTotal(), page.getSize(), page.getCurrent());
    }

    @Override
    public WarehouseDetailVO getWarehouseById(Long id) {
        log.info("查询仓库详情: id={}", id);

        WarehouseEntity entity = warehouseMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.WAREHOUSE_NOT_FOUND, BasicsErrorCode.MSG_WAREHOUSE_NOT_FOUND);
        }

        WarehouseDetailVO vo = new WarehouseDetailVO();
        BeanUtils.copyProperties(entity, vo);

        List<WarehouseZoneVO> zones = listZonesByWarehouseId(id);
        vo.setZones(zones);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarehouseVO createWarehouse(WarehouseCreateDTO dto) {
        log.info("创建仓库: {}", dto);

        // 校验仓库编码唯一性
        WarehouseEntity existEntity = warehouseMapper.selectOne(
                Wrappers.<WarehouseEntity>lambdaQuery()
                        .eq(WarehouseEntity::getWarehouseCode, dto.getWarehouseCode())
        );
        if (existEntity != null) {
            throw new BizException(BasicsErrorCode.WAREHOUSE_CODE_EXISTS, BasicsErrorCode.MSG_WAREHOUSE_CODE_EXISTS);
        }

        WarehouseEntity entity = new WarehouseEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        if (entity.getWarehouseType() == null) {
            entity.setWarehouseType(1);
        }

        warehouseMapper.insert(entity);
        log.info("创建仓库成功: id={}", entity.getId());

        return convertToWarehouseVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarehouseVO updateWarehouse(WarehouseUpdateDTO dto) {
        log.info("更新仓库: {}", dto);

        WarehouseEntity entity = warehouseMapper.selectById(dto.getId());
        if (entity == null) {
            throw new BizException(BasicsErrorCode.WAREHOUSE_NOT_FOUND, BasicsErrorCode.MSG_WAREHOUSE_NOT_FOUND);
        }

        BeanUtils.copyProperties(dto, entity);
        warehouseMapper.updateById(entity);
        log.info("更新仓库成功: id={}", dto.getId());

        return convertToWarehouseVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteWarehouse(Long id) {
        log.info("删除仓库: id={}", id);

        WarehouseEntity entity = warehouseMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.WAREHOUSE_NOT_FOUND, BasicsErrorCode.MSG_WAREHOUSE_NOT_FOUND);
        }

        // 校验是否存在库区
        Long zoneCount = warehouseZoneMapper.selectCount(
                Wrappers.<WarehouseZoneEntity>lambdaQuery()
                        .eq(WarehouseZoneEntity::getWarehouseId, id)
        );
        if (zoneCount > 0) {
            throw new BizException(BasicsErrorCode.WAREHOUSE_HAS_ZONES, BasicsErrorCode.MSG_WAREHOUSE_HAS_ZONES);
        }

        warehouseMapper.deleteById(id);
        log.info("删除仓库成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleWarehouseStatus(Long id, Integer status) {
        log.info("切换仓库状态: id={}, status={}", id, status);

        WarehouseEntity entity = warehouseMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.WAREHOUSE_NOT_FOUND, BasicsErrorCode.MSG_WAREHOUSE_NOT_FOUND);
        }

        entity.setStatus(status);
        warehouseMapper.updateById(entity);
        log.info("切换仓库状态成功: id={}, status={}", id, status);
    }

    // ==================== 库区管理 ====================

    @Override
    public List<WarehouseZoneVO> listZonesByWarehouseId(Long warehouseId) {
        log.debug("查询仓库库区列表: warehouseId={}", warehouseId);

        List<WarehouseZoneEntity> entities = warehouseZoneMapper.selectList(
                Wrappers.<WarehouseZoneEntity>lambdaQuery()
                        .eq(WarehouseZoneEntity::getWarehouseId, warehouseId)
                        .orderByDesc(WarehouseZoneEntity::getCreatedAt)
        );

        return entities.stream()
                .map(this::convertToZoneVO)
                .collect(Collectors.toList());
    }

    @Override
    public WarehouseZoneDetailVO getZoneById(Long id) {
        log.info("查询库区详情: id={}", id);

        WarehouseZoneEntity entity = warehouseZoneMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.ZONE_NOT_FOUND, BasicsErrorCode.MSG_ZONE_NOT_FOUND);
        }

        WarehouseZoneDetailVO vo = new WarehouseZoneDetailVO();
        BeanUtils.copyProperties(entity, vo);

        List<WarehouseLocationVO> locations = listLocationsByZoneId(id);
        vo.setLocations(locations);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarehouseZoneVO createZone(WarehouseZoneCreateDTO dto) {
        log.info("创建库区: {}", dto);

        // 校验仓库存在
        WarehouseEntity warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BizException(BasicsErrorCode.WAREHOUSE_NOT_FOUND, BasicsErrorCode.MSG_WAREHOUSE_NOT_FOUND);
        }

        // 校验库区编码在同一仓库内唯一
        WarehouseZoneEntity existEntity = warehouseZoneMapper.selectOne(
                Wrappers.<WarehouseZoneEntity>lambdaQuery()
                        .eq(WarehouseZoneEntity::getWarehouseId, dto.getWarehouseId())
                        .eq(WarehouseZoneEntity::getZoneCode, dto.getZoneCode())
        );
        if (existEntity != null) {
            throw new BizException(BasicsErrorCode.ZONE_CODE_EXISTS, BasicsErrorCode.MSG_ZONE_CODE_EXISTS);
        }

        WarehouseZoneEntity entity = new WarehouseZoneEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        if (entity.getZoneType() == null) {
            entity.setZoneType(1);
        }

        warehouseZoneMapper.insert(entity);
        log.info("创建库区成功: id={}", entity.getId());

        return convertToZoneVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarehouseZoneVO updateZone(WarehouseZoneUpdateDTO dto) {
        log.info("更新库区: {}", dto);

        WarehouseZoneEntity entity = warehouseZoneMapper.selectById(dto.getId());
        if (entity == null) {
            throw new BizException(BasicsErrorCode.ZONE_NOT_FOUND, BasicsErrorCode.MSG_ZONE_NOT_FOUND);
        }

        BeanUtils.copyProperties(dto, entity);
        warehouseZoneMapper.updateById(entity);
        log.info("更新库区成功: id={}", dto.getId());

        return convertToZoneVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteZone(Long id) {
        log.info("删除库区: id={}", id);

        WarehouseZoneEntity entity = warehouseZoneMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.ZONE_NOT_FOUND, BasicsErrorCode.MSG_ZONE_NOT_FOUND);
        }

        // 校验是否存在库位
        Long locationCount = warehouseLocationMapper.selectCount(
                Wrappers.<WarehouseLocationEntity>lambdaQuery()
                        .eq(WarehouseLocationEntity::getZoneId, id)
        );
        if (locationCount > 0) {
            throw new BizException(BasicsErrorCode.ZONE_HAS_LOCATIONS, BasicsErrorCode.MSG_ZONE_HAS_LOCATIONS);
        }

        warehouseZoneMapper.deleteById(id);
        log.info("删除库区成功: id={}", id);
    }

    // ==================== 库位管理 ====================

    @Override
    public List<WarehouseLocationVO> listLocationsByZoneId(Long zoneId) {
        log.debug("查询库区库位列表: zoneId={}", zoneId);

        List<WarehouseLocationEntity> entities = warehouseLocationMapper.selectList(
                Wrappers.<WarehouseLocationEntity>lambdaQuery()
                        .eq(WarehouseLocationEntity::getZoneId, zoneId)
                        .orderByDesc(WarehouseLocationEntity::getCreatedAt)
        );

        return entities.stream()
                .map(this::convertToLocationVO)
                .collect(Collectors.toList());
    }

    @Override
    public WarehouseLocationVO getLocationById(Long id) {
        log.info("查询库位详情: id={}", id);

        WarehouseLocationEntity entity = warehouseLocationMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.LOCATION_NOT_FOUND, BasicsErrorCode.MSG_LOCATION_NOT_FOUND);
        }

        return convertToLocationVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarehouseLocationVO createLocation(WarehouseLocationCreateDTO dto) {
        log.info("创建库位: {}", dto);

        // 校验仓库存在
        WarehouseEntity warehouse = warehouseMapper.selectById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new BizException(BasicsErrorCode.WAREHOUSE_NOT_FOUND, BasicsErrorCode.MSG_WAREHOUSE_NOT_FOUND);
        }

        // 校验库区存在
        WarehouseZoneEntity zone = warehouseZoneMapper.selectById(dto.getZoneId());
        if (zone == null) {
            throw new BizException(BasicsErrorCode.ZONE_NOT_FOUND, BasicsErrorCode.MSG_ZONE_NOT_FOUND);
        }

        // 校验库位编码在同一仓库内唯一
        WarehouseLocationEntity existEntity = warehouseLocationMapper.selectOne(
                Wrappers.<WarehouseLocationEntity>lambdaQuery()
                        .eq(WarehouseLocationEntity::getWarehouseId, dto.getWarehouseId())
                        .eq(WarehouseLocationEntity::getLocationCode, dto.getLocationCode())
        );
        if (existEntity != null) {
            throw new BizException(BasicsErrorCode.LOCATION_CODE_EXISTS, BasicsErrorCode.MSG_LOCATION_CODE_EXISTS);
        }

        WarehouseLocationEntity entity = new WarehouseLocationEntity();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        if (entity.getLocationType() == null) {
            entity.setLocationType(1);
        }

        warehouseLocationMapper.insert(entity);
        log.info("创建库位成功: id={}", entity.getId());

        return convertToLocationVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WarehouseLocationVO updateLocation(WarehouseLocationUpdateDTO dto) {
        log.info("更新库位: {}", dto);

        WarehouseLocationEntity entity = warehouseLocationMapper.selectById(dto.getId());
        if (entity == null) {
            throw new BizException(BasicsErrorCode.LOCATION_NOT_FOUND, BasicsErrorCode.MSG_LOCATION_NOT_FOUND);
        }

        BeanUtils.copyProperties(dto, entity);
        warehouseLocationMapper.updateById(entity);
        log.info("更新库位成功: id={}", dto.getId());

        return convertToLocationVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteLocation(Long id) {
        log.info("删除库位: id={}", id);

        WarehouseLocationEntity entity = warehouseLocationMapper.selectById(id);
        if (entity == null) {
            throw new BizException(BasicsErrorCode.LOCATION_NOT_FOUND, BasicsErrorCode.MSG_LOCATION_NOT_FOUND);
        }

        warehouseLocationMapper.deleteById(id);
        log.info("删除库位成功: id={}", id);
    }

    // ==================== 私有转换方法 ====================

    private WarehouseVO convertToWarehouseVO(WarehouseEntity entity) {
        WarehouseVO vo = new WarehouseVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private WarehouseZoneVO convertToZoneVO(WarehouseZoneEntity entity) {
        WarehouseZoneVO vo = new WarehouseZoneVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private WarehouseLocationVO convertToLocationVO(WarehouseLocationEntity entity) {
        WarehouseLocationVO vo = new WarehouseLocationVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
