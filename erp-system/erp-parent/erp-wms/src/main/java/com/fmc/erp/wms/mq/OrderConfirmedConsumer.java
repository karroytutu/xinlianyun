package com.fmc.erp.wms.mq;

import com.fmc.erp.wms.dto.InventoryReserveDTO;
import com.fmc.erp.wms.dto.InventoryReserveItemDTO;
import com.fmc.erp.wms.mq.event.OrderConfirmedEvent;
import com.fmc.erp.wms.service.IInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * 订单确认消息消费者
 * <p>
 * 监听订单确认事件，执行库存预留
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = "${erp.rocketmq.topics.order-confirmed}",
        consumerGroup = "${erp.rocketmq.consumer.group-prefix}wms_order_confirmed_consumer")
public class OrderConfirmedConsumer implements RocketMQListener<OrderConfirmedEvent> {

    private final IInventoryService inventoryService;

    @Value("${erp.rocketmq.topic-prefix:dev_}")
    private String topicPrefix;

    @Override
    public void onMessage(OrderConfirmedEvent event) {
        log.info("收到订单确认事件，orderId: {}, orderNo: {}", event.getOrderId(), event.getOrderNo());

        try {
            // 构建预留请求
            InventoryReserveDTO reserveDTO = new InventoryReserveDTO();
            reserveDTO.setOrderId(event.getOrderId());
            reserveDTO.setOrderNo(event.getOrderNo());
            reserveDTO.setWarehouseId(event.getWarehouseId());
            reserveDTO.setItems(event.getItems().stream()
                    .map(item -> {
                        InventoryReserveItemDTO dto = new InventoryReserveItemDTO();
                        dto.setSkuId(item.getSkuId());
                        dto.setSkuCode(item.getSkuCode());
                        dto.setSkuName(item.getSkuName());
                        dto.setReservedQty(item.getQuantity());
                        return dto;
                    })
                    .collect(Collectors.toList()));

            // 执行库存预留
            Long reserveId = inventoryService.reserveInventory(reserveDTO);
            log.info("订单确认事件处理成功，orderId: {}, reserveId: {}", event.getOrderId(), reserveId);

        } catch (Exception e) {
            log.error("订单确认事件处理失败，orderId: {}", event.getOrderId(), e);
            throw e;
        }
    }
}
