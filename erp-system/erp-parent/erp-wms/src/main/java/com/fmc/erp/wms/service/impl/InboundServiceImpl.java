package com.fmc.erp.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.WarehouseDTO;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.client.WarehouseClient;
import com.fmc.erp.wms.dto.InboundCreateDTO;
import com.fmc.erp.wms.dto.InboundItemDTO;
import com.fmc.erp.wms.dto.InboundQueryDTO;
import com.fmc.erp.wms.dto.InboundReceiveDTO;
import com.fmc.erp.wms.entity.WmsInboundEntity;
import com.fmc.erp.wms.entity.WmsInboundItemEntity;
import com.fmc.erp.wms.enums.InboundStatusEnum;
import com.fmc.erp.wms.enums.InboundTypeEnum;
import com.fmc.erp.wms.enums.WmsErrorCode;
import com.fmc.erp.wms.mapper.WmsInboundItemMapper;
import com.fmc.erp.wms.mapper.WmsInboundMapper;
import com.fmc.erp.wms.service.IInboundService;
import com.fmc.erp.wms.service.IInventoryService;
import com.fmc.erp.wms.service.ISerialNumberService;
import com.fmc.erp.wms.vo.InboundDetailVO;
import com.fmc.erp.wms.vo.InboundItemVO;
import com.fmc.erp.wms.vo.InboundVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 入库服务实现类
 * <p>
 * 提供入库单的管理功能实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InboundServiceImpl implements IInboundService {

    private final WmsInboundMapper inboundMapper;
    private final WmsInboundItemMapper inboundItemMapper;
    private final IInventoryService inventoryService;
    private final ISerialNumberService serialNumberService;
    private final WarehouseClient warehouseClient;

    // 入库单号前缀
    private static final String INBOUND_PREFIX = "IN";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInbound(InboundCreateDTO dto) {
        log.info("创建入库单: {}", dto);

        // 获取仓库信息
        String warehouseName = getWarehouseName(dto.getWarehouseId());

        // 生成入库单号
        String inboundNo = serialNumberService.generateSerialNumber(INBOUND_PREFIX);

        // 创建入库单主表
        WmsInboundEntity inbound = new WmsInboundEntity();
        inbound.setInboundNo(inboundNo);
        inbound.setWarehouseId(dto.getWarehouseId());
        inbound.setWarehouseName(warehouseName);
        inbound.setInboundType(dto.getInboundType());
        inbound.setSourceId(dto.getSourceId());
        inbound.setSourceNo(dto.getSourceNo());
        inbound.setSupplierId(dto.getSupplierId());
        inbound.setSupplierName(dto.getSupplierName());
        inbound.setStatus(InboundStatusEnum.DRAFT.getCode());
        inbound.setTotalQty(calculateTotalQty(dto.getItems()));
        inbound.setTotalAmount(calculateTotalAmount(dto.getItems()));
        inbound.setReceivedQty(BigDecimal.ZERO);
        inbound.setRemark(dto.getRemark());

        inboundMapper.insert(inbound);

        // 创建入库明细
        for (InboundItemDTO item : dto.getItems()) {
            WmsInboundItemEntity itemEntity = new WmsInboundItemEntity();
            BeanUtils.copyProperties(item, itemEntity);
            itemEntity.setInboundId(inbound.getId());
            itemEntity.setInboundNo(inboundNo);
            itemEntity.setReceivedQty(BigDecimal.ZERO);
            if (item.getBatchNo() == null || item.getBatchNo().isEmpty()) {
                itemEntity.setBatchNo(serialNumberService.generateBatchNo());
            }
            itemEntity.setAmount(item.getExpectQty().multiply(
                    item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO));

            inboundItemMapper.insert(itemEntity);
        }

        log.info("创建入库单成功: id={}, inboundNo={}", inbound.getId(), inboundNo);
        return inbound.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitInbound(Long inboundId) {
        log.info("提交入库单: inboundId={}", inboundId);

        WmsInboundEntity inbound = getInboundEntity(inboundId);

        // 校验状态
        InboundStatusEnum status = InboundStatusEnum.getByCode(inbound.getStatus());
        if (status == null || !status.canEdit()) {
            throw new BizException(WmsErrorCode.INBOUND_STATUS_INVALID.getCode(),
                    String.format("入库单状态不允许提交，当前状态: %s", status != null ? status.getDesc() : "未知"));
        }

        // 更新状态为待收货
        inbound.setStatus(InboundStatusEnum.PENDING_RECEIVE.getCode());
        inboundMapper.updateById(inbound);

        log.info("提交入库单成功: inboundId={}", inboundId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receiveInbound(InboundReceiveDTO dto) {
        log.info("收货操作: inboundId={}", dto.getInboundId());

        WmsInboundEntity inbound = getInboundEntity(dto.getInboundId());

        // 校验状态
        InboundStatusEnum status = InboundStatusEnum.getByCode(inbound.getStatus());
        if (status == null || !status.canReceive()) {
            throw new BizException(WmsErrorCode.INBOUND_STATUS_INVALID.getCode(),
                    String.format("入库单状态不允许收货，当前状态: %s", status != null ? status.getDesc() : "未知"));
        }

        // 获取入库明细列表
        List<WmsInboundItemEntity> items = inboundItemMapper.selectByInboundId(dto.getInboundId());

        // 处理每个收货明细
        BigDecimal totalReceivedQty = inbound.getReceivedQty();
        for (InboundReceiveDTO.InboundReceiveItemDTO receiveItem : dto.getItems()) {
            WmsInboundItemEntity item = findInboundItem(items, receiveItem.getItemId());
            if (item == null) {
                throw new BizException(WmsErrorCode.INBOUND_ITEM_NOT_FOUND.getCode(),
                        String.format("入库明细不存在: itemId=%d", receiveItem.getItemId()));
            }

            // 校验收货数量不能超过预期数量
            BigDecimal newReceivedQty = item.getReceivedQty().add(receiveItem.getReceivedQty());
            if (newReceivedQty.compareTo(item.getExpectQty()) > 0) {
                throw new BizException(WmsErrorCode.INBOUND_QTY_EXCEEDED.getCode(),
                        String.format("收货数量超出预期，SKU: %s，预期: %s，已收: %s，本次: %s",
                                item.getSkuName(), item.getExpectQty(), item.getReceivedQty(), receiveItem.getReceivedQty()));
            }

            // 更新明细收货数量
            item.setReceivedQty(newReceivedQty);
            if (receiveItem.getBatchNo() != null && !receiveItem.getBatchNo().isEmpty()) {
                item.setBatchNo(receiveItem.getBatchNo());
            }
            if (receiveItem.getLocationCode() != null) {
                item.setLocationCode(receiveItem.getLocationCode());
            }
            inboundItemMapper.updateById(item);

            // 增加库存
            inventoryService.increaseInventory(
                    inbound.getWarehouseId(),
                    inbound.getWarehouseName(),
                    item.getSkuId(),
                    item.getSkuCode(),
                    item.getSkuName(),
                    item.getBatchNo(),
                    receiveItem.getReceivedQty(),
                    item.getUnitPrice(),
                    item.getProductionDate(),
                    item.getExpiryDate(),
                    "INBOUND",
                    inbound.getId(),
                    inbound.getInboundNo()
            );

            totalReceivedQty = totalReceivedQty.add(receiveItem.getReceivedQty());
        }

        // 更新入库单主表
        inbound.setReceivedQty(totalReceivedQty);
        inbound.setReceivedAt(LocalDateTime.now());

        // 检查是否全部收货完成
        boolean allReceived = isAllItemsReceived(items, dto);
        if (allReceived) {
            inbound.setStatus(InboundStatusEnum.COMPLETED.getCode());
            inbound.setCompletedAt(LocalDateTime.now());
        } else {
            inbound.setStatus(InboundStatusEnum.RECEIVING.getCode());
        }

        inboundMapper.updateById(inbound);

        log.info("收货操作成功: inboundId={}, totalReceivedQty={}", dto.getInboundId(), totalReceivedQty);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeInbound(Long inboundId) {
        log.info("完成入库: inboundId={}", inboundId);

        WmsInboundEntity inbound = getInboundEntity(inboundId);

        // 校验状态
        InboundStatusEnum status = InboundStatusEnum.getByCode(inbound.getStatus());
        if (status != InboundStatusEnum.RECEIVING && status != InboundStatusEnum.PENDING_RECEIVE) {
            throw new BizException(WmsErrorCode.INBOUND_STATUS_INVALID.getCode(),
                    String.format("入库单状态不允许完成，当前状态: %s", status != null ? status.getDesc() : "未知"));
        }

        // 校验所有明细是否已收货完毕
        List<WmsInboundItemEntity> items = inboundItemMapper.selectByInboundId(inboundId);
        for (WmsInboundItemEntity item : items) {
            if (item.getReceivedQty().compareTo(item.getExpectQty()) < 0) {
                throw new BizException(WmsErrorCode.INBOUND_STATUS_INVALID.getCode(),
                        String.format("存在未收货完毕的明细，SKU: %s，预期: %s，已收: %s",
                                item.getSkuName(), item.getExpectQty(), item.getReceivedQty()));
            }
        }

        // 更新状态为已完成
        inbound.setStatus(InboundStatusEnum.COMPLETED.getCode());
        inbound.setCompletedAt(LocalDateTime.now());
        inboundMapper.updateById(inbound);

        // TODO: 发送入库完成消息（预留方法调用位置）
        // sendInboundCompletedMessage(inbound);

        log.info("完成入库成功: inboundId={}", inboundId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInbound(Long inboundId) {
        log.info("取消入库: inboundId={}", inboundId);

        WmsInboundEntity inbound = getInboundEntity(inboundId);

        // 校验状态
        InboundStatusEnum status = InboundStatusEnum.getByCode(inbound.getStatus());
        if (status == null || !status.canCancel()) {
            throw new BizException(WmsErrorCode.INBOUND_STATUS_INVALID.getCode(),
                    String.format("入库单状态不允许取消，当前状态: %s", status != null ? status.getDesc() : "未知"));
        }

        // 更新状态为已取消
        inbound.setStatus(InboundStatusEnum.CANCELLED.getCode());
        inboundMapper.updateById(inbound);

        log.info("取消入库成功: inboundId={}", inboundId);
    }

    @Override
    public InboundDetailVO getInboundDetail(Long inboundId) {
        log.info("查询入库单详情: inboundId={}", inboundId);

        WmsInboundEntity inbound = getInboundEntity(inboundId);
        InboundDetailVO vo = convertToDetailVO(inbound);

        // 查询明细列表
        List<WmsInboundItemEntity> items = inboundItemMapper.selectByInboundId(inboundId);
        List<InboundItemVO> itemVOs = items.stream()
                .map(this::convertToItemVO)
                .collect(Collectors.toList());
        vo.setItems(itemVOs);

        return vo;
    }

    @Override
    public PageResult<InboundVO> pageInbound(InboundQueryDTO dto) {
        log.info("分页查询入库单列表: {}", dto);

        LambdaQueryWrapper<WmsInboundEntity> wrapper = Wrappers.lambdaQuery();

        if (dto.getInboundNo() != null && !dto.getInboundNo().isEmpty()) {
            wrapper.like(WmsInboundEntity::getInboundNo, dto.getInboundNo());
        }
        if (dto.getWarehouseId() != null) {
            wrapper.eq(WmsInboundEntity::getWarehouseId, dto.getWarehouseId());
        }
        if (dto.getInboundType() != null) {
            wrapper.eq(WmsInboundEntity::getInboundType, dto.getInboundType());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(WmsInboundEntity::getStatus, dto.getStatus());
        }
        if (dto.getStartDate() != null) {
            wrapper.ge(WmsInboundEntity::getCreatedAt, dto.getStartDate().atStartOfDay());
        }
        if (dto.getEndDate() != null) {
            wrapper.le(WmsInboundEntity::getCreatedAt, dto.getEndDate().plusDays(1).atStartOfDay());
        }

        wrapper.orderByDesc(WmsInboundEntity::getCreatedAt);

        var page = inboundMapper.selectPage(dto.toPage(), wrapper);
        List<InboundVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, page.getTotal(), page.getSize(), page.getCurrent());
    }

    // ==================== 私有方法 ====================

    /**
     * 获取入库单实体
     */
    private WmsInboundEntity getInboundEntity(Long inboundId) {
        WmsInboundEntity inbound = inboundMapper.selectById(inboundId);
        if (inbound == null) {
            throw new BizException(WmsErrorCode.INBOUND_NOT_FOUND.getCode(),
                    String.format("入库单不存在: inboundId=%d", inboundId));
        }
        return inbound;
    }

    /**
     * 获取仓库名称
     */
    private String getWarehouseName(Long warehouseId) {
        try {
            Result<WarehouseDTO> result = warehouseClient.getWarehouseById(warehouseId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData().getWarehouseName();
            }
        } catch (Exception e) {
            log.warn("获取仓库信息失败: warehouseId={}", warehouseId, e);
        }
        return null;
    }

    /**
     * 计算总数量
     */
    private BigDecimal calculateTotalQty(List<InboundItemDTO> items) {
        return items.stream()
                .map(InboundItemDTO::getExpectQty)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 计算总金额
     */
    private BigDecimal calculateTotalAmount(List<InboundItemDTO> items) {
        return items.stream()
                .map(item -> item.getExpectQty().multiply(
                        item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 查找入库明细
     */
    private WmsInboundItemEntity findInboundItem(List<WmsInboundItemEntity> items, Long itemId) {
        return items.stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElse(null);
    }

    /**
     * 检查是否所有明细都已收货
     */
    private boolean isAllItemsReceived(List<WmsInboundItemEntity> items, InboundReceiveDTO dto) {
        // 更新items中已收货的数量
        for (InboundReceiveDTO.InboundReceiveItemDTO receiveItem : dto.getItems()) {
            WmsInboundItemEntity item = findInboundItem(items, receiveItem.getItemId());
            if (item != null) {
                item.setReceivedQty(item.getReceivedQty().add(receiveItem.getReceivedQty()));
            }
        }

        // 检查是否所有明细都已收货完毕
        return items.stream()
                .allMatch(item -> item.getReceivedQty().compareTo(item.getExpectQty()) >= 0);
    }

    /**
     * 转换为VO
     */
    private InboundVO convertToVO(WmsInboundEntity entity) {
        InboundVO vo = new InboundVO();
        BeanUtils.copyProperties(entity, vo);

        InboundStatusEnum status = InboundStatusEnum.getByCode(entity.getStatus());
        if (status != null) {
            vo.setStatusName(status.getDesc());
        }

        InboundTypeEnum type = InboundTypeEnum.getByCode(entity.getInboundType());
        if (type != null) {
            vo.setInboundTypeName(type.getDesc());
        }

        return vo;
    }

    /**
     * 转换为详情VO
     */
    private InboundDetailVO convertToDetailVO(WmsInboundEntity entity) {
        InboundDetailVO vo = new InboundDetailVO();
        BeanUtils.copyProperties(entity, vo);

        InboundStatusEnum status = InboundStatusEnum.getByCode(entity.getStatus());
        if (status != null) {
            vo.setStatusName(status.getDesc());
        }

        InboundTypeEnum type = InboundTypeEnum.getByCode(entity.getInboundType());
        if (type != null) {
            vo.setInboundTypeName(type.getDesc());
        }

        return vo;
    }

    /**
     * 转换明细为VO
     */
    private InboundItemVO convertToItemVO(WmsInboundItemEntity entity) {
        InboundItemVO vo = new InboundItemVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
