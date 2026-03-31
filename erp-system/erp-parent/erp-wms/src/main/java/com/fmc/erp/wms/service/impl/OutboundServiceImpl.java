package com.fmc.erp.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.wms.constant.WmsConstants;
import com.fmc.erp.wms.dto.OutboundCreateDTO;
import com.fmc.erp.wms.dto.OutboundItemDTO;
import com.fmc.erp.wms.dto.OutboundPickDTO;
import com.fmc.erp.wms.dto.OutboundQueryDTO;
import com.fmc.erp.wms.entity.WmsOutboundEntity;
import com.fmc.erp.wms.entity.WmsOutboundItemEntity;
import com.fmc.erp.wms.enums.OutboundStatusEnum;
import com.fmc.erp.wms.enums.OutboundTypeEnum;
import com.fmc.erp.wms.enums.WmsErrorCode;
import com.fmc.erp.wms.mapper.WmsOutboundItemMapper;
import com.fmc.erp.wms.mapper.WmsOutboundMapper;
import com.fmc.erp.wms.service.IOutboundService;
import com.fmc.erp.wms.service.IInventoryService;
import com.fmc.erp.wms.service.ISerialNumberService;
import com.fmc.erp.wms.vo.OutboundDetailVO;
import com.fmc.erp.wms.vo.OutboundItemVO;
import com.fmc.erp.wms.vo.OutboundVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 出库单服务实现类
 * <p>
 * 提供出库单的创建、拣货、核对、发货、取消等功能实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboundServiceImpl implements IOutboundService {

    private final WmsOutboundMapper outboundMapper;
    private final WmsOutboundItemMapper outboundItemMapper;
    private final IInventoryService inventoryService;
    private final ISerialNumberService serialNumberService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOutbound(OutboundCreateDTO dto) {
        log.info("创建出库单: warehouseId={}, outboundType={}", dto.getWarehouseId(), dto.getOutboundType());

        // 生成出库单号
        String outboundNo = serialNumberService.generateSerialNumber(WmsConstants.OUTBOUND_NO_PREFIX);

        // 创建出库单主表
        WmsOutboundEntity outbound = new WmsOutboundEntity();
        outbound.setOutboundNo(outboundNo);
        outbound.setWarehouseId(dto.getWarehouseId());
        outbound.setOutboundType(dto.getOutboundType());
        outbound.setOrderId(dto.getOrderId());
        outbound.setOrderNo(dto.getOrderNo());
        outbound.setCustomerId(dto.getCustomerId());
        outbound.setCustomerName(dto.getCustomerName());
        outbound.setStatus(OutboundStatusEnum.DRAFT.getCode());
        outbound.setTotalQty(BigDecimal.ZERO);
        outbound.setPickedQty(BigDecimal.ZERO);
        outbound.setShippedQty(BigDecimal.ZERO);
        outbound.setRemark(dto.getRemark());

        outboundMapper.insert(outbound);

        // 创建出库单明细
        BigDecimal totalQty = BigDecimal.ZERO;
        for (OutboundItemDTO itemDTO : dto.getItems()) {
            WmsOutboundItemEntity item = createOutboundItem(outbound, itemDTO);
            outboundItemMapper.insert(item);
            totalQty = totalQty.add(itemDTO.getQuantity());
        }

        // 更新总数量
        outbound.setTotalQty(totalQty);
        outboundMapper.updateById(outbound);

        log.info("出库单创建成功: id={}, outboundNo={}", outbound.getId(), outboundNo);
        return outbound.getId();
    }

    /**
     * 创建出库单明细
     */
    private WmsOutboundItemEntity createOutboundItem(WmsOutboundEntity outbound, OutboundItemDTO dto) {
        WmsOutboundItemEntity item = new WmsOutboundItemEntity();
        item.setOutboundId(outbound.getId());
        item.setOutboundNo(outbound.getOutboundNo());
        item.setSkuId(dto.getSkuId());
        item.setSkuCode(dto.getSkuCode());
        item.setSkuName(dto.getSkuName());
        item.setUnit(dto.getUnit());
        item.setBatchNo(dto.getBatchNo());
        item.setQuantity(dto.getQuantity());
        item.setPickedQty(BigDecimal.ZERO);
        item.setShippedQty(BigDecimal.ZERO);
        item.setLocationCode(dto.getLocationCode());
        item.setRemark(dto.getRemark());
        return item;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitOutbound(Long outboundId) {
        log.info("提交出库单: outboundId={}", outboundId);

        WmsOutboundEntity outbound = getOutboundEntity(outboundId);
        OutboundStatusEnum status = OutboundStatusEnum.getByCode(outbound.getStatus());

        if (status != OutboundStatusEnum.DRAFT) {
            throw new BizException(WmsErrorCode.OUTBOUND_STATUS_INVALID.getCode(),
                    "只有草稿状态的出库单可以提交");
        }

        outbound.setStatus(OutboundStatusEnum.PENDING_PICK.getCode());
        outboundMapper.updateById(outbound);

        log.info("出库单提交成功: outboundId={}", outboundId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pickOutbound(OutboundPickDTO dto) {
        log.info("拣货操作: outboundId={}", dto.getOutboundId());

        WmsOutboundEntity outbound = getOutboundEntity(dto.getOutboundId());
        OutboundStatusEnum status = OutboundStatusEnum.getByCode(outbound.getStatus());

        if (!status.canPick()) {
            throw new BizException(WmsErrorCode.OUTBOUND_STATUS_INVALID.getCode(),
                    "当前状态不允许拣货");
        }

        // 更新拣货明细
        BigDecimal totalPickedQty = BigDecimal.ZERO;
        for (OutboundPickDTO.OutboundPickItemDTO itemDTO : dto.getItems()) {
            WmsOutboundItemEntity item = outboundItemMapper.selectById(itemDTO.getItemId());
            if (item == null || !item.getOutboundId().equals(dto.getOutboundId())) {
                throw new BizException(WmsErrorCode.OUTBOUND_ITEM_NOT_FOUND.getCode(),
                        WmsErrorCode.OUTBOUND_ITEM_NOT_FOUND.getMessage());
            }

            item.setPickedQty(itemDTO.getPickedQty());
            item.setLocationCode(itemDTO.getLocationCode());
            outboundItemMapper.updateById(item);
            totalPickedQty = totalPickedQty.add(itemDTO.getPickedQty());
        }

        // 更新主表拣货数量
        outbound.setPickedQty(totalPickedQty);

        // 检查是否全部拣货完成
        if (isAllPicked(outbound)) {
            outbound.setStatus(OutboundStatusEnum.PENDING_CHECK.getCode());
            outbound.setPickedAt(LocalDateTime.now());
        } else if (status == OutboundStatusEnum.PENDING_PICK) {
            outbound.setStatus(OutboundStatusEnum.PICKING.getCode());
        }

        outboundMapper.updateById(outbound);
        log.info("拣货操作完成: outboundId={}", dto.getOutboundId());
    }

    /**
     * 检查是否全部拣货完成
     */
    private boolean isAllPicked(WmsOutboundEntity outbound) {
        List<WmsOutboundItemEntity> items = outboundItemMapper.selectByOutboundId(outbound.getId());
        for (WmsOutboundItemEntity item : items) {
            if (item.getPickedQty() == null ||
                    item.getPickedQty().compareTo(item.getQuantity()) < 0) {
                return false;
            }
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOutbound(Long outboundId) {
        log.info("核对确认出库单: outboundId={}", outboundId);

        WmsOutboundEntity outbound = getOutboundEntity(outboundId);
        OutboundStatusEnum status = OutboundStatusEnum.getByCode(outbound.getStatus());

        if (!status.canCheck()) {
            throw new BizException(WmsErrorCode.OUTBOUND_STATUS_INVALID.getCode(),
                    "当前状态不允许核对");
        }

        outbound.setStatus(OutboundStatusEnum.SHIPPED.getCode());
        outboundMapper.updateById(outbound);

        log.info("出库单核对确认完成: outboundId={}", outboundId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void shipOutbound(Long outboundId) {
        log.info("发货出库单: outboundId={}", outboundId);

        WmsOutboundEntity outbound = getOutboundEntity(outboundId);
        OutboundStatusEnum status = OutboundStatusEnum.getByCode(outbound.getStatus());

        if (!status.canShip()) {
            throw new BizException(WmsErrorCode.OUTBOUND_STATUS_INVALID.getCode(),
                    "当前状态不允许发货");
        }

        // 获取出库明细
        List<WmsOutboundItemEntity> items = outboundItemMapper.selectByOutboundId(outboundId);

        // 扣减库存并更新发货数量
        BigDecimal totalShippedQty = BigDecimal.ZERO;

        if (outbound.getReserveId() != null) {
            // 有预留：仅扣减预留（内部完成库存扣减）
            inventoryService.deductReserve(outbound.getReserveId());
            for (WmsOutboundItemEntity item : items) {
                item.setShippedQty(item.getPickedQty());
                outboundItemMapper.updateById(item);
                totalShippedQty = totalShippedQty.add(item.getShippedQty());
            }
        } else {
            // 无预留：按明细直接扣减
            for (WmsOutboundItemEntity item : items) {
                inventoryService.decreaseInventory(
                        outbound.getWarehouseId(),
                        item.getSkuId(),
                        item.getBatchNo(),
                        item.getPickedQty(),
                        WmsConstants.SOURCE_TYPE_OUTBOUND,
                        outboundId,
                        outbound.getOutboundNo()
                );
                item.setShippedQty(item.getPickedQty());
                outboundItemMapper.updateById(item);
                totalShippedQty = totalShippedQty.add(item.getShippedQty());
            }
        }

        // 更新出库单状态
        outbound.setShippedQty(totalShippedQty);
        outbound.setShippedAt(LocalDateTime.now());
        outbound.setStatus(OutboundStatusEnum.SHIPPED.getCode());
        outboundMapper.updateById(outbound);

        log.info("出库单发货成功: outboundId={}", outboundId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOutbound(Long outboundId) {
        log.info("取消出库单: outboundId={}", outboundId);

        WmsOutboundEntity outbound = getOutboundEntity(outboundId);
        OutboundStatusEnum status = OutboundStatusEnum.getByCode(outbound.getStatus());

        if (!status.canCancel()) {
            throw new BizException(WmsErrorCode.OUTBOUND_STATUS_INVALID.getCode(),
                    "当前状态不允许取消");
        }

        outbound.setStatus(OutboundStatusEnum.CANCELLED.getCode());
        outboundMapper.updateById(outbound);

        log.info("出库单取消成功: outboundId={}", outboundId);
    }

    @Override
    public OutboundDetailVO getOutboundDetail(Long outboundId) {
        WmsOutboundEntity outbound = getOutboundEntity(outboundId);
        OutboundDetailVO vo = convertToDetailVO(outbound);

        // 查询明细
        List<WmsOutboundItemEntity> items = outboundItemMapper.selectByOutboundId(outboundId);
        List<OutboundItemVO> itemVOs = items.stream()
                .map(this::convertToItemVO)
                .collect(Collectors.toList());
        vo.setItems(itemVOs);

        return vo;
    }

    @Override
    public PageResult<OutboundVO> pageOutbound(OutboundQueryDTO dto) {
        Page<WmsOutboundEntity> page = dto.toPage();
        LambdaQueryWrapper<WmsOutboundEntity> wrapper = buildQueryWrapper(dto);

        Page<WmsOutboundEntity> result = outboundMapper.selectPage(page, wrapper);
        List<OutboundVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateToDelivering(Long outboundId) {
        WmsOutboundEntity outbound = getOutboundEntity(outboundId);
        outbound.setStatus(OutboundStatusEnum.DELIVERING.getCode());
        outboundMapper.updateById(outbound);
        log.info("出库单状态更新为配送中: outboundId={}", outboundId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateToDelivered(Long outboundId) {
        WmsOutboundEntity outbound = getOutboundEntity(outboundId);
        outbound.setStatus(OutboundStatusEnum.DELIVERED.getCode());
        outboundMapper.updateById(outbound);
        log.info("出库单状态更新为已送达: outboundId={}", outboundId);
    }

    /**
     * 获取出库单实体
     */
    private WmsOutboundEntity getOutboundEntity(Long outboundId) {
        WmsOutboundEntity outbound = outboundMapper.selectById(outboundId);
        if (outbound == null) {
            throw new BizException(WmsErrorCode.OUTBOUND_NOT_FOUND.getCode(),
                    WmsErrorCode.OUTBOUND_NOT_FOUND.getMessage());
        }
        return outbound;
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<WmsOutboundEntity> buildQueryWrapper(OutboundQueryDTO dto) {
        LambdaQueryWrapper<WmsOutboundEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(dto.getOutboundNo() != null, WmsOutboundEntity::getOutboundNo, dto.getOutboundNo())
                .eq(dto.getWarehouseId() != null, WmsOutboundEntity::getWarehouseId, dto.getWarehouseId())
                .eq(dto.getOutboundType() != null, WmsOutboundEntity::getOutboundType, dto.getOutboundType())
                .eq(dto.getStatus() != null, WmsOutboundEntity::getStatus, dto.getStatus())
                .eq(dto.getOrderId() != null, WmsOutboundEntity::getOrderId, dto.getOrderId())
                .orderByDesc(WmsOutboundEntity::getCreatedAt);
        return wrapper;
    }

    /**
     * 转换为列表VO
     */
    private OutboundVO convertToVO(WmsOutboundEntity entity) {
        OutboundVO vo = new OutboundVO();
        BeanUtils.copyProperties(entity, vo);
        OutboundStatusEnum status = OutboundStatusEnum.getByCode(entity.getStatus());
        if (status != null) {
            vo.setStatusName(status.getDesc());
        }
        OutboundTypeEnum type = OutboundTypeEnum.getByCode(entity.getOutboundType());
        if (type != null) {
            vo.setOutboundTypeName(type.getDesc());
        }
        return vo;
    }

    /**
     * 转换为详情VO
     */
    private OutboundDetailVO convertToDetailVO(WmsOutboundEntity entity) {
        OutboundDetailVO vo = new OutboundDetailVO();
        BeanUtils.copyProperties(entity, vo);
        OutboundStatusEnum status = OutboundStatusEnum.getByCode(entity.getStatus());
        if (status != null) {
            vo.setStatusName(status.getDesc());
        }
        OutboundTypeEnum type = OutboundTypeEnum.getByCode(entity.getOutboundType());
        if (type != null) {
            vo.setOutboundTypeName(type.getDesc());
        }
        return vo;
    }

    /**
     * 转换为明细VO
     */
    private OutboundItemVO convertToItemVO(WmsOutboundItemEntity entity) {
        OutboundItemVO vo = new OutboundItemVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
