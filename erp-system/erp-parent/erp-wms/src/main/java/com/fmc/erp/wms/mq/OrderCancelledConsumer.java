package com.fmc.erp.wms.mq;

import com.fmc.erp.wms.mq.event.OrderCancelledEvent;
import com.fmc.erp.wms.service.IInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/**
 * 订单取消消息消费者
 * <p>
 * 监听订单取消事件，释放库存预留
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = "${erp.rocketmq.topics.order-cancelled}",
        consumerGroup = "${erp.rocketmq.consumer.group-prefix}wms_order_cancelled_consumer")
public class OrderCancelledConsumer implements RocketMQListener<OrderCancelledEvent> {

    private final IInventoryService inventoryService;

    @Override
    public void onMessage(OrderCancelledEvent event) {
        log.info("收到订单取消事件，orderId: {}, orderNo: {}", event.getOrderId(), event.getOrderNo());

        try {
            // 释放库存预留
            inventoryService.releaseReserve(event.getOrderId(), event.getCancelReason());
            log.info("订单取消事件处理成功，orderId: {}", event.getOrderId());

        } catch (Exception e) {
            log.error("订单取消事件处理失败，orderId: {}", event.getOrderId(), e);
            throw e;
        }
    }
}
