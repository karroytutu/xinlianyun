package com.fmc.erp.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.wms.dto.InventoryAdjustDTO;
import com.fmc.erp.wms.dto.InventoryQueryDTO;
import com.fmc.erp.wms.dto.InventoryReserveDTO;
import com.fmc.erp.wms.dto.InventoryReserveItemDTO;
import com.fmc.erp.wms.entity.WmsInventoryEntity;
import com.fmc.erp.wms.entity.WmsInventoryLogEntity;
import com.fmc.erp.wms.entity.WmsInventoryReserveEntity;
import com.fmc.erp.wms.entity.WmsInventoryReserveItemEntity;
import com.fmc.erp.wms.enums.InventoryChangeTypeEnum;
import com.fmc.erp.wms.enums.ReserveStatusEnum;
import com.fmc.erp.wms.enums.WmsErrorCode;
import com.fmc.erp.wms.mapper.WmsInventoryLogMapper;
import com.fmc.erp.wms.mapper.WmsInventoryMapper;
import com.fmc.erp.wms.mapper.WmsInventoryReserveItemMapper;
import com.fmc.erp.wms.mapper.WmsInventoryReserveMapper;
import com.fmc.erp.wms.service.IInventoryService;
import com.fmc.erp.wms.service.ISerialNumberService;
import com.fmc.erp.wms.vo.InventoryLogVO;
import com.fmc.erp.wms.vo.InventoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 库存服务实现类
 * <p>
 * 提供库存管理的核心功能实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements IInventoryService {

    private final WmsInventoryMapper inventoryMapper;
    private final WmsInventoryLogMapper inventoryLogMapper;
    private final WmsInventoryReserveMapper reserveMapper;
    private final WmsInventoryReserveItemMapper reserveItemMapper;
    private final ISerialNumberService serialNumberService;

    // ==================== 库存操作 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseInventory(Long warehouseId, String warehouseName, Long skuId, String skuCode,
                                  String skuName, String batchNo, BigDecimal qty, BigDecimal costPrice,
                                  LocalDate productionDate, LocalDate expiryDate, String sourceType,
                                  Long sourceId, String sourceNo) {
        log.info("库存增加: warehouseId={}, skuId={}, batchNo={}, qty={}", warehouseId, skuId, batchNo, qty);

        // 查找库存记录
        WmsInventoryEntity inventory = inventoryMapper.selectByWarehouseSkuBatch(warehouseId, skuId, batchNo);

        if (inventory == null) {
            // 创建新库存记录
            inventory = createInventory(warehouseId, warehouseName, skuId, skuCode, skuName, batchNo,
                    qty, costPrice, productionDate, expiryDate);
        } else {
            // 更新现有库存
            BigDecimal beforeQty = inventory.getActualQty();
            BigDecimal afterQty = beforeQty.add(qty);

            // 更新库存数量
            inventory.setActualQty(afterQty);
            inventory.setAvailableQty(calculateAvailableQty(inventory));
            inventory.setCostPrice(costPrice);
            inventory.setLastInboundAt(LocalDateTime.now());

            // 更新生产和有效期（如果提供了新值）
            if (productionDate != null) {
                inventory.setProductionDate(productionDate);
            }
            if (expiryDate != null) {
                inventory.setExpiryDate(expiryDate);
            }

            // 乐观锁更新
            int rows = inventoryMapper.updateInventoryQty(inventory.getId(), inventory.getActualQty(),
                    inventory.getReservedQty(), inventory.getFrozenQty(), inventory.getAvailableQty(),
                    inventory.getVersion());
            if (rows == 0) {
                throw new BizException(WmsErrorCode.RESERVE_FAILED.getCode(), "库存更新冲突，请重试");
            }
        }

        // 记录库存变动日志
        saveInventoryLog(inventory, InventoryChangeTypeEnum.INBOUND, qty, sourceType, sourceId, sourceNo, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decreaseInventory(Long warehouseId, Long skuId, String batchNo, BigDecimal qty,
                                  String sourceType, Long sourceId, String sourceNo) {
        log.info("库存扣减: warehouseId={}, skuId={}, batchNo={}, qty={}", warehouseId, skuId, batchNo, qty);

        // 查找库存记录
        WmsInventoryEntity inventory = getInventoryEntity(warehouseId, skuId, batchNo);

        // 检查可用库存是否充足
        if (inventory.getAvailableQty().compareTo(qty) < 0) {
            throw new BizException(WmsErrorCode.INVENTORY_NOT_ENOUGH.getCode(), 
                    String.format("库存不足，SKU ID: %d，可用: %s，需要: %s", 
                            skuId, inventory.getAvailableQty(), qty));
        }

        BigDecimal beforeQty = inventory.getActualQty();
        BigDecimal afterQty = beforeQty.subtract(qty);

        // 更新库存数量
        inventory.setActualQty(afterQty);
        inventory.setAvailableQty(calculateAvailableQty(inventory));
        inventory.setLastOutboundAt(LocalDateTime.now());

        // 乐观锁更新
        int rows = inventoryMapper.updateInventoryQty(inventory.getId(), inventory.getActualQty(),
                inventory.getReservedQty(), inventory.getFrozenQty(), inventory.getAvailableQty(),
                inventory.getVersion());
        if (rows == 0) {
            throw new BizException(WmsErrorCode.DEDUCT_FAILED.getCode(), "库存扣减冲突，请重试");
        }

        // 记录库存变动日志
        saveInventoryLog(inventory, InventoryChangeTypeEnum.OUTBOUND, qty.negate(), 
                sourceType, sourceId, sourceNo, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long reserveInventory(InventoryReserveDTO dto) {
        log.info("库存预留: orderId={}, warehouseId={}", dto.getOrderId(), dto.getWarehouseId());

        // 检查是否已预留（幂等）
        WmsInventoryReserveEntity existReserve = reserveMapper.selectByOrderId(dto.getOrderId());
        if (existReserve != null && existReserve.getStatus().equals(ReserveStatusEnum.RESERVED.getCode())) {
            log.info("订单已预留库存，跳过: orderId={}, reserveId={}", dto.getOrderId(), existReserve.getId());
            return existReserve.getId();
        }

        // 校验并预留库存
        for (InventoryReserveItemDTO item : dto.getItems()) {
            BigDecimal totalAvailable = getTotalAvailableQty(dto.getWarehouseId(), item.getSkuId());
            if (totalAvailable.compareTo(item.getReservedQty()) < 0) {
                throw new BizException(WmsErrorCode.INVENTORY_NOT_ENOUGH.getCode(),
                        String.format("库存不足，SKU ID: %d，可用: %s，需要: %s",
                                item.getSkuId(), totalAvailable, item.getReservedQty()));
            }
        }

        // 创建预留记录
        WmsInventoryReserveEntity reserve = new WmsInventoryReserveEntity();
        reserve.setReserveNo(serialNumberService.generateSerialNumber("RS"));
        reserve.setOrderId(dto.getOrderId());
        reserve.setOrderNo(dto.getOrderNo());
        reserve.setWarehouseId(dto.getWarehouseId());
        reserve.setReserveType(1); // 订单预留
        reserve.setStatus(ReserveStatusEnum.RESERVED.getCode());
        reserve.setTotalQty(calculateTotalReserveQty(dto.getItems()));
        reserve.setDeductedQty(BigDecimal.ZERO);
        reserve.setReleasedQty(BigDecimal.ZERO);
        reserve.setReservedAt(LocalDateTime.now());
        reserve.setExpireAt(LocalDateTime.now().plusDays(1)); // 默认1天过期

        reserveMapper.insert(reserve);

        // 创建预留明细并更新库存
        for (InventoryReserveItemDTO item : dto.getItems()) {
            // 创建预留明细
            WmsInventoryReserveItemEntity reserveItem = new WmsInventoryReserveItemEntity();
            reserveItem.setReserveId(reserve.getId());
            reserveItem.setReserveNo(reserve.getReserveNo());
            reserveItem.setSkuId(item.getSkuId());
            reserveItem.setSkuCode(item.getSkuCode());
            reserveItem.setSkuName(item.getSkuName());
            reserveItem.setReservedQty(item.getReservedQty());
            reserveItem.setDeductedQty(BigDecimal.ZERO);
            reserveItem.setReleasedQty(BigDecimal.ZERO);

            reserveItemMapper.insert(reserveItem);

            // 更新库存预留数量
            updateReservedQty(dto.getWarehouseId(), item.getSkuId(), item.getReservedQty().negate());

            // 记录日志
            WmsInventoryEntity inventory = findAnyInventory(dto.getWarehouseId(), item.getSkuId());
            if (inventory != null) {
                saveInventoryLog(inventory, InventoryChangeTypeEnum.RESERVE, item.getReservedQty().negate(),
                        "ORDER", dto.getOrderId(), dto.getOrderNo(), null);
            }
        }

        log.info("库存预留成功: reserveId={}, reserveNo={}", reserve.getId(), reserve.getReserveNo());
        return reserve.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseReserve(Long orderId, String reason) {
        log.info("释放预留: orderId={}, reason={}", orderId, reason);

        // 查找预留记录
        WmsInventoryReserveEntity reserve = reserveMapper.selectByOrderId(orderId);
        if (reserve == null) {
            log.warn("未找到预留记录: orderId={}", orderId);
            return;
        }

        // 检查状态
        ReserveStatusEnum status = ReserveStatusEnum.getByCode(reserve.getStatus());
        if (status == null || !status.canRelease()) {
            throw new BizException(WmsErrorCode.RESERVE_FAILED.getCode(), "预留状态不允许释放");
        }

        // 查找预留明细
        List<WmsInventoryReserveItemEntity> items = reserveItemMapper.selectByReserveId(reserve.getId());

        // 释放预留
        for (WmsInventoryReserveItemEntity item : items) {
            BigDecimal releaseQty = item.getReservedQty().subtract(item.getDeductedQty()).subtract(item.getReleasedQty());
            if (releaseQty.compareTo(BigDecimal.ZERO) > 0) {
                // 更新库存
                updateReservedQty(reserve.getWarehouseId(), item.getSkuId(), releaseQty);

                // 更新明细
                item.setReleasedQty(item.getReleasedQty().add(releaseQty));
                reserveItemMapper.updateById(item);

                // 记录日志
                WmsInventoryEntity inventory = findAnyInventory(reserve.getWarehouseId(), item.getSkuId());
                if (inventory != null) {
                    saveInventoryLog(inventory, InventoryChangeTypeEnum.RELEASE, releaseQty,
                            "ORDER_CANCEL", orderId, reserve.getOrderNo(), reason);
                }
            }
        }

        // 更新预留状态
        reserve.setStatus(ReserveStatusEnum.RELEASED.getCode());
        reserve.setReleasedQty(reserve.getTotalQty().subtract(reserve.getDeductedQty()));
        reserve.setReleasedAt(LocalDateTime.now());
        reserve.setReleaseReason(reason);
        reserveMapper.updateById(reserve);

        log.info("释放预留成功: orderId={}", orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductReserve(Long reserveId) {
        log.info("扣减预留: reserveId={}", reserveId);

        // 查找预留记录
        WmsInventoryReserveEntity reserve = reserveMapper.selectById(reserveId);
        if (reserve == null) {
            throw new BizException(WmsErrorCode.RESERVE_FAILED.getCode(), "预留记录不存在");
        }

        // 检查状态
        ReserveStatusEnum status = ReserveStatusEnum.getByCode(reserve.getStatus());
        if (status == null || !status.canDeduct()) {
            throw new BizException(WmsErrorCode.DEDUCT_FAILED.getCode(), "预留状态不允许扣减");
        }

        // 查找预留明细
        List<WmsInventoryReserveItemEntity> items = reserveItemMapper.selectByReserveId(reserve.getId());

        // 扣减库存（将预留转为实际扣减）
        for (WmsInventoryReserveItemEntity item : items) {
            BigDecimal deductQty = item.getReservedQty().subtract(item.getDeductedQty()).subtract(item.getReleasedQty());
            if (deductQty.compareTo(BigDecimal.ZERO) > 0) {
                // 扣减实际库存
                decreaseInventory(reserve.getWarehouseId(), item.getSkuId(), item.getBatchNo(), deductQty,
                        "OUTBOUND", reserve.getOrderId(), reserve.getOrderNo());

                // 减少预留数量
                updateReservedQty(reserve.getWarehouseId(), item.getSkuId(), deductQty);

                // 更新明细
                item.setDeductedQty(item.getDeductedQty().add(deductQty));
                reserveItemMapper.updateById(item);
            }
        }

        // 更新预留状态
        reserve.setStatus(ReserveStatusEnum.DEDUCTED.getCode());
        reserve.setDeductedQty(reserve.getTotalQty().subtract(reserve.getReleasedQty()));
        reserve.setDeductedAt(LocalDateTime.now());
        reserveMapper.updateById(reserve);

        log.info("扣减预留成功: reserveId={}", reserveId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeInventory(Long warehouseId, Long skuId, String batchNo, BigDecimal qty,
                                String sourceType, Long sourceId, String sourceNo) {
        log.info("冻结库存: warehouseId={}, skuId={}, batchNo={}, qty={}", warehouseId, skuId, batchNo, qty);

        WmsInventoryEntity inventory = getInventoryEntity(warehouseId, skuId, batchNo);

        // 检查可用库存
        if (inventory.getAvailableQty().compareTo(qty) < 0) {
            throw new BizException(WmsErrorCode.INVENTORY_NOT_ENOUGH.getCode(), "可用库存不足，无法冻结");
        }

        // 更新冻结数量
        inventory.setFrozenQty(inventory.getFrozenQty().add(qty));
        inventory.setAvailableQty(calculateAvailableQty(inventory));

        int rows = inventoryMapper.updateInventoryQty(inventory.getId(), inventory.getActualQty(),
                inventory.getReservedQty(), inventory.getFrozenQty(), inventory.getAvailableQty(),
                inventory.getVersion());
        if (rows == 0) {
            throw new BizException(WmsErrorCode.RESERVE_FAILED.getCode(), "库存冻结冲突，请重试");
        }

        // 记录日志
        saveInventoryLog(inventory, InventoryChangeTypeEnum.FREEZE, qty.negate(),
                sourceType, sourceId, sourceNo, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfreezeInventory(Long warehouseId, Long skuId, String batchNo, BigDecimal qty,
                                  String sourceType, Long sourceId, String sourceNo) {
        log.info("解冻库存: warehouseId={}, skuId={}, batchNo={}, qty={}", warehouseId, skuId, batchNo, qty);

        WmsInventoryEntity inventory = getInventoryEntity(warehouseId, skuId, batchNo);

        // 检查冻结数量
        if (inventory.getFrozenQty().compareTo(qty) < 0) {
            throw new BizException(WmsErrorCode.ADJUST_FAILED.getCode(), "冻结数量不足，无法解冻");
        }

        // 更新冻结数量
        inventory.setFrozenQty(inventory.getFrozenQty().subtract(qty));
        inventory.setAvailableQty(calculateAvailableQty(inventory));

        int rows = inventoryMapper.updateInventoryQty(inventory.getId(), inventory.getActualQty(),
                inventory.getReservedQty(), inventory.getFrozenQty(), inventory.getAvailableQty(),
                inventory.getVersion());
        if (rows == 0) {
            throw new BizException(WmsErrorCode.RESERVE_FAILED.getCode(), "库存解冻冲突，请重试");
        }

        // 记录日志
        saveInventoryLog(inventory, InventoryChangeTypeEnum.UNFREEZE, qty,
                sourceType, sourceId, sourceNo, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustInventory(InventoryAdjustDTO dto) {
        log.info("库存调整: warehouseId={}, skuId={}, batchNo={}, adjustQty={}",
                dto.getWarehouseId(), dto.getSkuId(), dto.getBatchNo(), dto.getAdjustQty());

        WmsInventoryEntity inventory = getInventoryEntity(dto.getWarehouseId(), dto.getSkuId(), dto.getBatchNo());

        BigDecimal beforeQty = inventory.getActualQty();
        BigDecimal afterQty = beforeQty.add(dto.getAdjustQty());

        // 检查调整后数量不能为负
        if (afterQty.compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException(WmsErrorCode.ADJUST_FAILED.getCode(), "调整后库存不能为负数");
        }

        // 更新库存
        inventory.setActualQty(afterQty);
        inventory.setAvailableQty(calculateAvailableQty(inventory));

        int rows = inventoryMapper.updateInventoryQty(inventory.getId(), inventory.getActualQty(),
                inventory.getReservedQty(), inventory.getFrozenQty(), inventory.getAvailableQty(),
                inventory.getVersion());
        if (rows == 0) {
            throw new BizException(WmsErrorCode.ADJUST_FAILED.getCode(), "库存调整冲突，请重试");
        }

        // 记录日志
        saveInventoryLog(inventory, InventoryChangeTypeEnum.ADJUST, dto.getAdjustQty(),
                "MANUAL", null, null, dto.getReason());
    }

    // ==================== 库存查询 ====================

    @Override
    public PageResult<InventoryVO> pageInventory(InventoryQueryDTO dto) {
        log.info("分页查询库存: {}", dto);

        LambdaQueryWrapper<WmsInventoryEntity> wrapper = Wrappers.lambdaQuery();

        if (dto.getWarehouseId() != null) {
            wrapper.eq(WmsInventoryEntity::getWarehouseId, dto.getWarehouseId());
        }
        if (dto.getSkuId() != null) {
            wrapper.eq(WmsInventoryEntity::getSkuId, dto.getSkuId());
        }
        if (dto.getSkuCode() != null) {
            wrapper.like(WmsInventoryEntity::getSkuCode, dto.getSkuCode());
        }
        if (dto.getBatchNo() != null) {
            wrapper.eq(WmsInventoryEntity::getBatchNo, dto.getBatchNo());
        }

        wrapper.orderByDesc(WmsInventoryEntity::getCreatedAt);

        var page = inventoryMapper.selectPage(dto.toPage(), wrapper);
        List<InventoryVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, page.getTotal(), page.getSize(), page.getCurrent());
    }

    @Override
    public List<InventoryVO> listAlertInventory(Long warehouseId) {
        log.info("查询库存预警列表: warehouseId={}", warehouseId);

        List<WmsInventoryEntity> entities = inventoryMapper.selectAlertInventory(warehouseId);
        return entities.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public InventoryVO getInventory(Long warehouseId, Long skuId, String batchNo) {
        WmsInventoryEntity entity = inventoryMapper.selectByWarehouseSkuBatch(warehouseId, skuId, batchNo);
        return entity != null ? convertToVO(entity) : null;
    }

    @Override
    public PageResult<InventoryLogVO> pageInventoryLog(Long warehouseId, Long skuId, Integer page, Integer size) {
        log.info("查询库存变动日志: warehouseId={}, skuId={}", warehouseId, skuId);

        LambdaQueryWrapper<WmsInventoryLogEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(WmsInventoryLogEntity::getWarehouseId, warehouseId);
        if (skuId != null) {
            wrapper.eq(WmsInventoryLogEntity::getSkuId, skuId);
        }
        wrapper.orderByDesc(WmsInventoryLogEntity::getCreatedAt);

        var pageParam = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<WmsInventoryLogEntity>(page, size);
        var pageResult = inventoryLogMapper.selectPage(pageParam, wrapper);

        List<InventoryLogVO> voList = pageResult.getRecords().stream()
                .map(this::convertLogToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, pageResult.getTotal(), pageResult.getSize(), pageResult.getCurrent());
    }

    @Override
    public boolean checkInventorySufficient(Long warehouseId, Long skuId, String batchNo, BigDecimal requiredQty) {
        if (batchNo != null) {
            WmsInventoryEntity inventory = inventoryMapper.selectByWarehouseSkuBatch(warehouseId, skuId, batchNo);
            return inventory != null && inventory.getAvailableQty().compareTo(requiredQty) >= 0;
        } else {
            BigDecimal totalAvailable = getTotalAvailableQty(warehouseId, skuId);
            return totalAvailable.compareTo(requiredQty) >= 0;
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 创建库存记录
     */
    private WmsInventoryEntity createInventory(Long warehouseId, String warehouseName, Long skuId,
                                               String skuCode, String skuName, String batchNo,
                                               BigDecimal qty, BigDecimal costPrice,
                                               LocalDate productionDate, LocalDate expiryDate) {
        WmsInventoryEntity inventory = new WmsInventoryEntity();
        inventory.setWarehouseId(warehouseId);
        inventory.setWarehouseName(warehouseName);
        inventory.setSkuId(skuId);
        inventory.setSkuCode(skuCode);
        inventory.setSkuName(skuName);
        inventory.setBatchNo(batchNo);
        inventory.setActualQty(qty);
        inventory.setReservedQty(BigDecimal.ZERO);
        inventory.setFrozenQty(BigDecimal.ZERO);
        inventory.setAvailableQty(qty);
        inventory.setInTransitQty(BigDecimal.ZERO);
        inventory.setCostPrice(costPrice);
        inventory.setProductionDate(productionDate);
        inventory.setExpiryDate(expiryDate);
        inventory.setLastInboundAt(LocalDateTime.now());

        inventoryMapper.insert(inventory);
        return inventory;
    }

    /**
     * 计算可用库存
     */
    private BigDecimal calculateAvailableQty(WmsInventoryEntity inventory) {
        return inventory.getActualQty()
                .subtract(inventory.getReservedQty())
                .subtract(inventory.getFrozenQty());
    }

    /**
     * 获取库存实体
     */
    private WmsInventoryEntity getInventoryEntity(Long warehouseId, Long skuId, String batchNo) {
        WmsInventoryEntity inventory = inventoryMapper.selectByWarehouseSkuBatch(warehouseId, skuId, batchNo);
        if (inventory == null) {
            throw new BizException(WmsErrorCode.INVENTORY_NOT_FOUND.getCode(),
                    String.format("库存不存在: warehouseId=%d, skuId=%d, batchNo=%s", warehouseId, skuId, batchNo));
        }
        return inventory;
    }

    /**
     * 获取SKU的总可用库存
     */
    private BigDecimal getTotalAvailableQty(Long warehouseId, Long skuId) {
        LambdaQueryWrapper<WmsInventoryEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(WmsInventoryEntity::getWarehouseId, warehouseId)
               .eq(WmsInventoryEntity::getSkuId, skuId);

        List<WmsInventoryEntity> inventories = inventoryMapper.selectList(wrapper);
        return inventories.stream()
                .map(WmsInventoryEntity::getAvailableQty)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 查找任意一个库存记录（用于日志记录）
     */
    private WmsInventoryEntity findAnyInventory(Long warehouseId, Long skuId) {
        LambdaQueryWrapper<WmsInventoryEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(WmsInventoryEntity::getWarehouseId, warehouseId)
               .eq(WmsInventoryEntity::getSkuId, skuId)
               .last("LIMIT 1");
        return inventoryMapper.selectOne(wrapper);
    }

    /**
     * 更新预留数量
     * <p>
     * delta &lt; 0 表示增加预留，delta &gt; 0 表示释放预留
     * 按 FIFO（批次号排序）规则将预留量分摊到各行库存上
     * </p>
     */
    private void updateReservedQty(Long warehouseId, Long skuId, BigDecimal delta) {
        // 查出所有该仓库+SKU的库存记录，按 batch_no 排序（FIFO）
        List<WmsInventoryEntity> inventoryList = inventoryMapper.selectList(
                new LambdaQueryWrapper<WmsInventoryEntity>()
                        .eq(WmsInventoryEntity::getWarehouseId, warehouseId)
                        .eq(WmsInventoryEntity::getSkuId, skuId)
                        .eq(WmsInventoryEntity::getIsDeleted, 0)
                        .orderByAsc(WmsInventoryEntity::getBatchNo)
        );

        if (inventoryList.isEmpty()) {
            throw new BizException(WmsErrorCode.INVENTORY_NOT_FOUND.getCode(),
                    String.format("库存不存在: warehouseId=%d, skuId=%d", warehouseId, skuId));
        }

        BigDecimal remaining = delta.abs();

        if (delta.compareTo(BigDecimal.ZERO) < 0) {
            // delta < 0 表示增加预留：按可用量从各批次分摊
            for (WmsInventoryEntity inv : inventoryList) {
                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }
                BigDecimal available = inv.getActualQty().subtract(inv.getReservedQty()).subtract(inv.getFrozenQty());
                if (available.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                BigDecimal toReserve = remaining.min(available);
                inv.setReservedQty(inv.getReservedQty().add(toReserve));
                inv.setAvailableQty(calculateAvailableQty(inv));

                int rows = inventoryMapper.updateInventoryQty(inv.getId(), inv.getActualQty(),
                        inv.getReservedQty(), inv.getFrozenQty(), inv.getAvailableQty(), inv.getVersion());
                if (rows == 0) {
                    throw new BizException(WmsErrorCode.INVENTORY_UPDATE_CONFLICT.getCode(),
                            WmsErrorCode.INVENTORY_UPDATE_CONFLICT.getMessage());
                }
                remaining = remaining.subtract(toReserve);
            }
            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                throw new BizException(WmsErrorCode.INVENTORY_NOT_ENOUGH.getCode(),
                        String.format("库存不足，SKU ID: %d，缺少: %s", skuId, remaining));
            }
        } else {
            // delta > 0 表示释放预留：从已预留的批次中释放
            for (WmsInventoryEntity inv : inventoryList) {
                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }
                if (inv.getReservedQty().compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                BigDecimal toRelease = remaining.min(inv.getReservedQty());
                inv.setReservedQty(inv.getReservedQty().subtract(toRelease));
                inv.setAvailableQty(calculateAvailableQty(inv));

                int rows = inventoryMapper.updateInventoryQty(inv.getId(), inv.getActualQty(),
                        inv.getReservedQty(), inv.getFrozenQty(), inv.getAvailableQty(), inv.getVersion());
                if (rows == 0) {
                    throw new BizException(WmsErrorCode.INVENTORY_UPDATE_CONFLICT.getCode(),
                            WmsErrorCode.INVENTORY_UPDATE_CONFLICT.getMessage());
                }
                remaining = remaining.subtract(toRelease);
            }
        }
    }

    /**
     * 计算总预留数量
     */
    private BigDecimal calculateTotalReserveQty(List<InventoryReserveItemDTO> items) {
        return items.stream()
                .map(InventoryReserveItemDTO::getReservedQty)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 保存库存变动日志
     */
    private void saveInventoryLog(WmsInventoryEntity inventory, InventoryChangeTypeEnum changeType,
                                  BigDecimal changeQty, String sourceType, Long sourceId,
                                  String sourceNo, String remark) {
        WmsInventoryLogEntity logEntity = new WmsInventoryLogEntity();
        logEntity.setWarehouseId(inventory.getWarehouseId());
        logEntity.setSkuId(inventory.getSkuId());
        logEntity.setBatchNo(inventory.getBatchNo());
        logEntity.setChangeType(changeType.getCode());
        logEntity.setChangeQty(changeQty);
        logEntity.setBeforeQty(inventory.getActualQty().subtract(changeQty));
        logEntity.setAfterQty(inventory.getActualQty());
        logEntity.setSourceType(sourceType);
        logEntity.setSourceId(sourceId);
        logEntity.setSourceNo(sourceNo);
        logEntity.setRemark(remark);
        logEntity.setCreatedAt(LocalDateTime.now());
        logEntity.setCreatedBy(SecurityUtil.getCurrentUserIdOrSystem());

        inventoryLogMapper.insert(logEntity);
    }

    /**
     * 转换为VO
     */
    private InventoryVO convertToVO(WmsInventoryEntity entity) {
        InventoryVO vo = new InventoryVO();
        BeanUtils.copyProperties(entity, vo);

        // 计算预警状态
        String alertStatus = "正常";
        if (entity.getMinStock() != null && entity.getAvailableQty().compareTo(entity.getMinStock()) < 0) {
            alertStatus = "偏低";
        } else if (entity.getMaxStock() != null && entity.getMaxStock().compareTo(BigDecimal.ZERO) > 0
                && entity.getActualQty().compareTo(entity.getMaxStock()) > 0) {
            alertStatus = "偏高";
        }
        vo.setAlertStatus(alertStatus);

        return vo;
    }

    /**
     * 转换日志为VO
     */
    private InventoryLogVO convertLogToVO(WmsInventoryLogEntity entity) {
        InventoryLogVO vo = new InventoryLogVO();
        BeanUtils.copyProperties(entity, vo);

        InventoryChangeTypeEnum changeType = InventoryChangeTypeEnum.getByCode(entity.getChangeType());
        if (changeType != null) {
            vo.setChangeTypeName(changeType.getDesc());
        }

        return vo;
    }
}
