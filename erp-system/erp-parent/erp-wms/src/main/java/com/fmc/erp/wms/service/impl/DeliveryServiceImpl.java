package com.fmc.erp.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.wms.constant.WmsConstants;
import com.fmc.erp.wms.dto.DeliveryCreateDTO;
import com.fmc.erp.wms.dto.DeliveryDispatchDTO;
import com.fmc.erp.wms.dto.DeliveryQueryDTO;
import com.fmc.erp.wms.dto.DeliverySignDTO;
import com.fmc.erp.wms.entity.WmsDeliveryEntity;
import com.fmc.erp.wms.enums.DeliveryStatusEnum;
import com.fmc.erp.wms.enums.WmsErrorCode;
import com.fmc.erp.wms.mapper.WmsDeliveryMapper;
import com.fmc.erp.wms.service.IDeliveryService;
import com.fmc.erp.wms.service.IOutboundService;
import com.fmc.erp.wms.service.ISerialNumberService;
import com.fmc.erp.wms.vo.DeliveryDetailVO;
import com.fmc.erp.wms.vo.DeliveryVO;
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
 * 配送单服务实现类
 * <p>
 * 提供配送单的创建、调度、配送、签收等功能实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryServiceImpl implements IDeliveryService {

    private final WmsDeliveryMapper deliveryMapper;
    private final IOutboundService outboundService;
    private final ISerialNumberService serialNumberService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDelivery(DeliveryCreateDTO dto) {
        log.info("创建配送单: orderId={}, outboundId={}", dto.getOrderId(), dto.getOutboundId());

        // 生成配送单号
        String deliveryNo = serialNumberService.generateSerialNumber(WmsConstants.DELIVERY_NO_PREFIX);

        // 创建配送单
        WmsDeliveryEntity delivery = new WmsDeliveryEntity();
        delivery.setDeliveryNo(deliveryNo);
        delivery.setOrderId(dto.getOrderId());
        delivery.setOrderNo(dto.getOrderNo());
        delivery.setOutboundId(dto.getOutboundId());
        delivery.setOutboundNo(dto.getOutboundNo());
        delivery.setWarehouseId(dto.getWarehouseId());
        delivery.setCustomerId(dto.getCustomerId());
        delivery.setCustomerName(dto.getCustomerName());
        delivery.setCustomerPhone(dto.getCustomerPhone());
        delivery.setDestination(dto.getDestination());
        delivery.setStatus(DeliveryStatusEnum.PENDING_SHIP.getCode());
        delivery.setTotalQty(dto.getTotalQty() != null ? dto.getTotalQty() : BigDecimal.ZERO);
        delivery.setSignedQty(BigDecimal.ZERO);
        delivery.setRemark(dto.getRemark());

        deliveryMapper.insert(delivery);

        log.info("配送单创建成功: id={}, deliveryNo={}", delivery.getId(), deliveryNo);
        return delivery.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dispatchDelivery(DeliveryDispatchDTO dto) {
        log.info("分配配送员: deliveryId={}", dto.getDeliveryId());

        WmsDeliveryEntity delivery = getDeliveryEntity(dto.getDeliveryId());
        DeliveryStatusEnum status = DeliveryStatusEnum.getByCode(delivery.getStatus());

        if (!status.canShip()) {
            throw new BizException(WmsErrorCode.OUTBOUND_STATUS_INVALID.getCode(),
                    "当前状态不允许分配配送员");
        }

        // 更新配送员和车辆信息
        delivery.setDeliveryPersonId(dto.getDeliveryPersonId());
        delivery.setDeliveryPerson(dto.getDeliveryPerson());
        delivery.setDeliveryPhone(dto.getDeliveryPhone());
        delivery.setVehicleId(dto.getVehicleId());
        delivery.setVehicleNo(dto.getVehicleNo());

        deliveryMapper.updateById(delivery);

        log.info("配送员分配成功: deliveryId={}", dto.getDeliveryId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startDelivery(Long deliveryId) {
        log.info("开始配送: deliveryId={}", deliveryId);

        WmsDeliveryEntity delivery = getDeliveryEntity(deliveryId);
        DeliveryStatusEnum status = DeliveryStatusEnum.getByCode(delivery.getStatus());

        if (!status.canShip()) {
            throw new BizException(WmsErrorCode.OUTBOUND_STATUS_INVALID.getCode(),
                    "当前状态不允许开始配送");
        }

        // 更新配送单状态
        delivery.setStatus(DeliveryStatusEnum.DELIVERING.getCode());
        delivery.setShippedAt(LocalDateTime.now());
        deliveryMapper.updateById(delivery);

        // 更新关联出库单状态为配送中
        if (delivery.getOutboundId() != null) {
            outboundService.updateToDelivering(delivery.getOutboundId());
        }

        log.info("配送开始成功: deliveryId={}", deliveryId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signDelivery(DeliverySignDTO dto) {
        log.info("签收确认: deliveryId={}", dto.getDeliveryId());

        WmsDeliveryEntity delivery = getDeliveryEntity(dto.getDeliveryId());
        DeliveryStatusEnum status = DeliveryStatusEnum.getByCode(delivery.getStatus());

        if (!status.canSign()) {
            throw new BizException(WmsErrorCode.OUTBOUND_STATUS_INVALID.getCode(),
                    "当前状态不允许签收");
        }

        // 判断是否异常签收
        boolean isException = Boolean.TRUE.equals(dto.getExceptionFlag()) ||
                dto.getSignedQty().compareTo(delivery.getTotalQty()) < 0;

        // 更新签收信息
        delivery.setSignedQty(dto.getSignedQty());
        delivery.setSignedBy(dto.getSignedBy());
        delivery.setSignedAt(LocalDateTime.now());
        delivery.setSignRemark(dto.getSignRemark());
        delivery.setDeliveredAt(LocalDateTime.now());

        // 更新状态
        if (isException) {
            delivery.setStatus(DeliveryStatusEnum.SIGN_EXCEPTION.getCode());
            log.info("签收异常: deliveryId={}, expected={}, actual={}",
                    dto.getDeliveryId(), delivery.getTotalQty(), dto.getSignedQty());
        } else {
            delivery.setStatus(DeliveryStatusEnum.DELIVERED.getCode());
        }

        deliveryMapper.updateById(delivery);

        // 更新关联出库单状态为已送达
        if (delivery.getOutboundId() != null) {
            outboundService.updateToDelivered(delivery.getOutboundId());
        }

        log.info("签收确认成功: deliveryId={}, status={}", dto.getDeliveryId(), delivery.getStatus());
    }

    @Override
    public DeliveryDetailVO getDeliveryDetail(Long deliveryId) {
        WmsDeliveryEntity delivery = getDeliveryEntity(deliveryId);
        return convertToDetailVO(delivery);
    }

    @Override
    public PageResult<DeliveryVO> pageDelivery(DeliveryQueryDTO dto) {
        Page<WmsDeliveryEntity> page = dto.toPage();
        LambdaQueryWrapper<WmsDeliveryEntity> wrapper = buildQueryWrapper(dto);

        Page<WmsDeliveryEntity> result = deliveryMapper.selectPage(page, wrapper);
        List<DeliveryVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    /**
     * 获取配送单实体
     */
    private WmsDeliveryEntity getDeliveryEntity(Long deliveryId) {
        WmsDeliveryEntity delivery = deliveryMapper.selectById(deliveryId);
        if (delivery == null) {
            throw new BizException(WmsErrorCode.OUTBOUND_NOT_FOUND.getCode(), "配送单不存在");
        }
        return delivery;
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<WmsDeliveryEntity> buildQueryWrapper(DeliveryQueryDTO dto) {
        LambdaQueryWrapper<WmsDeliveryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(dto.getDeliveryNo() != null, WmsDeliveryEntity::getDeliveryNo, dto.getDeliveryNo())
                .eq(dto.getOrderId() != null, WmsDeliveryEntity::getOrderId, dto.getOrderId())
                .eq(dto.getStatus() != null, WmsDeliveryEntity::getStatus, dto.getStatus())
                .eq(dto.getWarehouseId() != null, WmsDeliveryEntity::getWarehouseId, dto.getWarehouseId())
                .orderByDesc(WmsDeliveryEntity::getCreatedAt);
        return wrapper;
    }

    /**
     * 转换为列表VO
     */
    private DeliveryVO convertToVO(WmsDeliveryEntity entity) {
        DeliveryVO vo = new DeliveryVO();
        BeanUtils.copyProperties(entity, vo);
        DeliveryStatusEnum status = DeliveryStatusEnum.getByCode(entity.getStatus());
        if (status != null) {
            vo.setStatusName(status.getDesc());
        }
        return vo;
    }

    /**
     * 转换为详情VO
     */
    private DeliveryDetailVO convertToDetailVO(WmsDeliveryEntity entity) {
        DeliveryDetailVO vo = new DeliveryDetailVO();
        BeanUtils.copyProperties(entity, vo);
        DeliveryStatusEnum status = DeliveryStatusEnum.getByCode(entity.getStatus());
        if (status != null) {
            vo.setStatusName(status.getDesc());
        }
        return vo;
    }
}
