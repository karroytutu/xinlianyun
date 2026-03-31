package com.fmc.erp.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.client.SkuClient;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.SkuDTO;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.order.dto.app.AppCancelOrderDTO;
import com.fmc.erp.order.dto.app.AppCreateOrderDTO;
import com.fmc.erp.order.dto.app.AppCreateOrderItemDTO;
import com.fmc.erp.order.entity.OrdSalesOrder;
import com.fmc.erp.order.entity.OrdSalesOrderItem;
import com.fmc.erp.order.enums.OrderErrorCode;
import com.fmc.erp.order.enums.SalesOrderStatusEnum;
import com.fmc.erp.order.mapper.SalesOrderItemMapper;
import com.fmc.erp.order.mapper.SalesOrderMapper;
import com.fmc.erp.order.service.AppOrderService;
import com.fmc.erp.order.vo.app.AppCreateOrderResultVO;
import com.fmc.erp.order.vo.app.AppOrderCountVO;
import com.fmc.erp.order.vo.app.AppOrderDetailVO;
import com.fmc.erp.order.vo.app.AppOrderItemVO;
import com.fmc.erp.order.vo.app.AppOrderListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * C端订单服务实现
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppOrderServiceImpl implements AppOrderService {

    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    private final SkuClient skuClient;

    /**
     * C端订单来源：3-小程序
     */
    private static final int ORDER_SOURCE_MINIAPP = 3;

    /**
     * 订单号前缀
     */
    private static final String ORDER_NO_PREFIX = "SO";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppCreateOrderResultVO createOrder(Long customerId, AppCreateOrderDTO dto) {
        log.info("C端创建订单，customerId: {}", customerId);

        // 1. 批量获取SKU信息
        List<Long> skuIds = dto.getItems().stream()
                .map(AppCreateOrderItemDTO::getSkuId)
                .collect(Collectors.toList());
        Result<List<SkuDTO>> skuResult = skuClient.getSkuByIds(skuIds);
        if (!skuResult.isSuccess() || skuResult.getData() == null) {
            throw new BizException(OrderErrorCode.ORDER_ITEMS_EMPTY.getCode(), "获取SKU信息失败");
        }
        List<SkuDTO> skuList = skuResult.getData();
        Map<Long, SkuDTO> skuMap = skuList.stream().collect(Collectors.toMap(SkuDTO::getId, s -> s));

        // 2. 校验SKU有效性
        for (AppCreateOrderItemDTO item : dto.getItems()) {
            SkuDTO sku = skuMap.get(item.getSkuId());
            if (sku == null) {
                throw new BizException(OrderErrorCode.ORDER_ITEMS_EMPTY.getCode(),
                        "SKU不存在：" + item.getSkuId());
            }
            if (sku.getStatus() == null || sku.getStatus() != 1) {
                throw new BizException(OrderErrorCode.ORDER_STATUS_INVALID.getCode(),
                        "商品已下架：" + sku.getSkuName());
            }
        }

        // 3. 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        int itemCount = 0;
        BigDecimal totalQuantity = BigDecimal.ZERO;

        List<OrdSalesOrderItem> orderItems = new ArrayList<>();
        int itemNo = 1;
        for (AppCreateOrderItemDTO itemDTO : dto.getItems()) {
            SkuDTO sku = skuMap.get(itemDTO.getSkuId());
            BigDecimal qty = BigDecimal.valueOf(itemDTO.getQuantity());
            BigDecimal unitPrice = sku.getSalePrice() != null ? sku.getSalePrice() : BigDecimal.ZERO;
            BigDecimal amount = unitPrice.multiply(qty);

            totalAmount = totalAmount.add(amount);
            totalQuantity = totalQuantity.add(qty);
            itemCount++;

            OrdSalesOrderItem item = new OrdSalesOrderItem();
            item.setItemNo(itemNo++);
            item.setProductId(sku.getProductId());
            item.setProductCode(sku.getProductCode());
            item.setProductName(sku.getProductName());
            item.setSkuId(sku.getId());
            item.setSkuCode(sku.getSkuCode());
            item.setSkuName(sku.getSkuName());
            item.setSpec(sku.getSpec());
            item.setUnit(sku.getUnit());
            item.setBarcode(sku.getBarcode());
            item.setQuantity(qty);
            item.setUnitPrice(unitPrice);
            item.setCostPrice(sku.getCostPrice());
            item.setDiscountRate(BigDecimal.ZERO);
            item.setDiscountAmount(BigDecimal.ZERO);
            item.setAmount(amount);
            item.setTaxRate(BigDecimal.ZERO);
            item.setTaxAmount(BigDecimal.ZERO);
            item.setDeliveredQuantity(BigDecimal.ZERO);
            item.setReturnedQuantity(BigDecimal.ZERO);
            item.setIsGift(0);
            orderItems.add(item);
        }

        // 4. 计算优惠金额（暂时不处理优惠券逻辑）
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal actualAmount = totalAmount.subtract(discountAmount);

        // 5. 生成订单号
        String orderNo = generateOrderNo();

        // 6. 创建订单主表
        OrdSalesOrder order = new OrdSalesOrder();
        order.setOrderNo(orderNo);
        order.setCustomerId(customerId);
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus(SalesOrderStatusEnum.SUBMITTED.getCode());
        order.setPaymentStatus(1); // 未支付
        order.setDeliveryStatus(1); // 待配送
        order.setItemCount(itemCount);
        order.setTotalQuantity(totalQuantity);
        order.setOrderAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setActualAmount(actualAmount);
        order.setPaidAmount(BigDecimal.ZERO);
        order.setReceivableAmount(actualAmount);
        order.setDeliveryFee(BigDecimal.ZERO);
        order.setApprovalStatus(1); // 无需审批
        order.setSource(ORDER_SOURCE_MINIAPP);
        order.setCouponId(dto.getCouponId());
        order.setRemark(dto.getRemark());

        // 设置收货地址信息
        order.setReceiverName(dto.getReceiverName());
        order.setReceiverPhone(dto.getReceiverPhone());
        order.setProvince(dto.getProvince());
        order.setCity(dto.getCity());
        order.setDistrict(dto.getDistrict());
        order.setReceiverAddress(dto.getDetailAddress());

        salesOrderMapper.insert(order);

        // 7. 保存订单明细
        for (OrdSalesOrderItem item : orderItems) {
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
            salesOrderItemMapper.insert(item);
        }

        // 8. 返回结果
        AppCreateOrderResultVO result = new AppCreateOrderResultVO();
        result.setOrderId(order.getId());
        result.setOrderNo(orderNo);
        result.setTotalAmount(totalAmount);
        result.setDiscountAmount(discountAmount);
        result.setPayableAmount(actualAmount);
        return result;
    }

    @Override
    public PageResult<AppOrderListVO> pageOrders(Long customerId, String status, int page, int size) {
        log.info("C端查询订单列表，customerId: {}, status: {}", customerId, status);

        LambdaQueryWrapper<OrdSalesOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrdSalesOrder::getCustomerId, customerId);

        // 状态筛选
        if (status != null && !"ALL".equalsIgnoreCase(status)) {
            List<Integer> statusCodes = resolveStatusCodes(status);
            if (!statusCodes.isEmpty()) {
                wrapper.in(OrdSalesOrder::getOrderStatus, statusCodes);
            }
        }
        wrapper.orderByDesc(OrdSalesOrder::getCreatedAt);

        IPage<OrdSalesOrder> pageResult = salesOrderMapper.selectPage(
                new Page<>(page, size), wrapper);

        // 转换为VO
        List<AppOrderListVO> voList = pageResult.getRecords().stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, pageResult.getTotal(), pageResult.getSize(), pageResult.getCurrent());
    }

    @Override
    public AppOrderDetailVO getOrderDetail(Long customerId, Long orderId) {
        log.info("C端查询订单详情，customerId: {}, orderId: {}", customerId, orderId);

        OrdSalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null || order.getIsDeleted() == 1) {
            throw new BizException(OrderErrorCode.ORDER_NOT_FOUND.getCode(), "订单不存在");
        }
        // 校验ownership
        if (!customerId.equals(order.getCustomerId())) {
            throw new BizException(OrderErrorCode.ORDER_NOT_FOUND.getCode(), "订单不存在");
        }

        // 查询订单明细
        LambdaQueryWrapper<OrdSalesOrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrdSalesOrderItem::getOrderId, orderId)
                .orderByAsc(OrdSalesOrderItem::getItemNo);
        List<OrdSalesOrderItem> items = salesOrderItemMapper.selectList(itemWrapper);

        AppOrderDetailVO vo = convertToDetailVO(order, items);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long customerId, Long orderId, AppCancelOrderDTO dto) {
        log.info("C端取消订单，customerId: {}, orderId: {}", customerId, orderId);

        OrdSalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null || order.getIsDeleted() == 1) {
            throw new BizException(OrderErrorCode.ORDER_NOT_FOUND.getCode(), "订单不存在");
        }
        // 校验ownership
        if (!customerId.equals(order.getCustomerId())) {
            throw new BizException(OrderErrorCode.ORDER_NOT_FOUND.getCode(), "订单不存在");
        }
        // 只能取消SUBMITTED（已提交/PENDING）状态
        if (SalesOrderStatusEnum.SUBMITTED.getCode() != order.getOrderStatus()) {
            throw new BizException(OrderErrorCode.ORDER_STATUS_INVALID.getCode(),
                    "只能取消待审核状态的订单");
        }

        OrdSalesOrder update = new OrdSalesOrder();
        update.setId(orderId);
        update.setOrderStatus(SalesOrderStatusEnum.CANCELLED.getCode());
        update.setRemark(dto.getCancelReason());
        update.setVersion(order.getVersion());
        salesOrderMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceipt(Long customerId, Long orderId) {
        log.info("C端确认收货，customerId: {}, orderId: {}", customerId, orderId);

        OrdSalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null || order.getIsDeleted() == 1) {
            throw new BizException(OrderErrorCode.ORDER_NOT_FOUND.getCode(), "订单不存在");
        }
        // 校验ownership
        if (!customerId.equals(order.getCustomerId())) {
            throw new BizException(OrderErrorCode.ORDER_NOT_FOUND.getCode(), "订单不存在");
        }
        // 只能确认SHIPPED（配送中）状态
        if (SalesOrderStatusEnum.SHIPPED.getCode() != order.getOrderStatus()) {
            throw new BizException(OrderErrorCode.ORDER_STATUS_INVALID.getCode(),
                    "只能对配送中的订单确认收货");
        }

        OrdSalesOrder update = new OrdSalesOrder();
        update.setId(orderId);
        update.setOrderStatus(SalesOrderStatusEnum.DELIVERED.getCode());
        update.setActualDeliveryTime(LocalDateTime.now());
        update.setVersion(order.getVersion());
        salesOrderMapper.updateById(update);
    }

    @Override
    public AppOrderCountVO countByStatus(Long customerId) {
        log.info("C端统计订单数量，customerId: {}", customerId);

        AppOrderCountVO countVO = new AppOrderCountVO();

        // 待审核（SUBMITTED=2）
        countVO.setPending(countByCustomerAndStatus(customerId,
                List.of(SalesOrderStatusEnum.SUBMITTED.getCode())));

        // 已确认（CONFIRMED=3, IN_WAREHOUSE=4）
        countVO.setConfirmed(countByCustomerAndStatus(customerId,
                List.of(SalesOrderStatusEnum.CONFIRMED.getCode(),
                        SalesOrderStatusEnum.IN_WAREHOUSE.getCode())));

        // 配送中（SHIPPED=5）
        countVO.setDelivering(countByCustomerAndStatus(customerId,
                List.of(SalesOrderStatusEnum.SHIPPED.getCode())));

        // 已完成（DELIVERED=6, COMPLETED=7）
        countVO.setCompleted(countByCustomerAndStatus(customerId,
                List.of(SalesOrderStatusEnum.DELIVERED.getCode(),
                        SalesOrderStatusEnum.COMPLETED.getCode())));

        // 已取消（CANCELLED=8）
        countVO.setCancelled(countByCustomerAndStatus(customerId,
                List.of(SalesOrderStatusEnum.CANCELLED.getCode())));

        return countVO;
    }

    // ======= 私有方法 =======

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long nano = System.nanoTime() % 1_000_000L;
        return ORDER_NO_PREFIX + dateStr + String.format("%06d", nano);
    }

    /**
     * 将状态字符串转换为状态码列表
     */
    private List<Integer> resolveStatusCodes(String status) {
        return switch (status.toUpperCase()) {
            case "PENDING" -> List.of(SalesOrderStatusEnum.SUBMITTED.getCode());
            case "CONFIRMED" -> List.of(
                    SalesOrderStatusEnum.CONFIRMED.getCode(),
                    SalesOrderStatusEnum.IN_WAREHOUSE.getCode());
            case "DELIVERING" -> List.of(SalesOrderStatusEnum.SHIPPED.getCode());
            case "COMPLETED" -> List.of(
                    SalesOrderStatusEnum.DELIVERED.getCode(),
                    SalesOrderStatusEnum.COMPLETED.getCode());
            case "CANCELLED" -> List.of(SalesOrderStatusEnum.CANCELLED.getCode());
            default -> List.of();
        };
    }

    /**
     * 按客户ID和状态统计订单数量
     */
    private long countByCustomerAndStatus(Long customerId, List<Integer> statusCodes) {
        LambdaQueryWrapper<OrdSalesOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrdSalesOrder::getCustomerId, customerId)
                .in(OrdSalesOrder::getOrderStatus, statusCodes);
        return salesOrderMapper.selectCount(wrapper);
    }

    /**
     * 转换为列表VO
     */
    private AppOrderListVO convertToListVO(OrdSalesOrder order) {
        AppOrderListVO vo = new AppOrderListVO();
        vo.setOrderId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setStatus(order.getOrderStatus());
        vo.setStatusName(getStatusName(order.getOrderStatus()));
        vo.setTotalAmount(order.getOrderAmount());
        vo.setPayableAmount(order.getActualAmount());
        vo.setItemCount(order.getItemCount());
        vo.setCreateTime(order.getCreatedAt());

        // 查询第一件商品信息
        LambdaQueryWrapper<OrdSalesOrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrdSalesOrderItem::getOrderId, order.getId())
                .orderByAsc(OrdSalesOrderItem::getItemNo)
                .last("LIMIT 1");
        OrdSalesOrderItem firstItem = salesOrderItemMapper.selectOne(itemWrapper);
        if (firstItem != null) {
            vo.setFirstItemName(firstItem.getProductName() != null ?
                    firstItem.getProductName() : firstItem.getSkuName());
            vo.setFirstItemImage(firstItem.getImageUrl());
        }
        return vo;
    }

    /**
     * 转换为详情VO
     */
    private AppOrderDetailVO convertToDetailVO(OrdSalesOrder order, List<OrdSalesOrderItem> items) {
        AppOrderDetailVO vo = new AppOrderDetailVO();
        vo.setOrderId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setStatus(order.getOrderStatus());
        vo.setStatusName(getStatusName(order.getOrderStatus()));
        vo.setTotalAmount(order.getOrderAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setPayableAmount(order.getActualAmount());
        vo.setDeliveryFee(order.getDeliveryFee());
        vo.setItemCount(order.getItemCount());
        vo.setCreateTime(order.getCreatedAt());
        vo.setReceiverName(order.getReceiverName());
        vo.setReceiverPhone(order.getReceiverPhone());
        vo.setReceiverAddress(order.getReceiverAddress());
        vo.setProvince(order.getProvince());
        vo.setCity(order.getCity());
        vo.setDistrict(order.getDistrict());
        vo.setRemark(order.getRemark());

        // 转换明细
        List<AppOrderItemVO> itemVOs = items.stream()
                .map(this::convertToItemVO)
                .collect(Collectors.toList());
        vo.setItems(itemVOs);
        return vo;
    }

    /**
     * 转换订单明细VO
     */
    private AppOrderItemVO convertToItemVO(OrdSalesOrderItem item) {
        AppOrderItemVO vo = new AppOrderItemVO();
        vo.setItemId(item.getId());
        vo.setProductName(item.getProductName());
        vo.setSkuName(item.getSkuName());
        vo.setSpecs(item.getSpec());
        vo.setPrice(item.getUnitPrice());
        vo.setQuantity(item.getQuantity());
        vo.setSubtotal(item.getAmount());
        vo.setImage(item.getImageUrl());
        return vo;
    }

    /**
     * 获取订单状态中文名称
     */
    private String getStatusName(Integer statusCode) {
        if (statusCode == null) return "";
        SalesOrderStatusEnum status = SalesOrderStatusEnum.fromCode(statusCode);
        return status != null ? status.getDescription() : "";
    }
}
