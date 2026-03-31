package com.fmc.erp.wms.mq;

import com.fmc.erp.wms.mq.event.InboundCompletedEvent;
import com.fmc.erp.wms.mq.event.OutboundCompletedEvent;
import com.fmc.erp.wms.mq.event.OrderShippedEvent;
import com.fmc.erp.wms.mq.event.OrderDeliveredEvent;
import com.fmc.erp.wms.mq.event.InventoryUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * WMS消息生产者
 * <p>
 * 负责发送仓储相关的消息事件
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WmsMessageProducer {

    private final RocketMQTemplate rocketMQTemplate;

    @Value("${erp.rocketmq.topics.inbound-completed:${erp.rocketmq.topic-prefix:dev_}inbound_completed}")
    private String inboundCompletedTopic;

    @Value("${erp.rocketmq.topics.outbound-completed:${erp.rocketmq.topic-prefix:dev_}outbound_completed}")
    private String outboundCompletedTopic;

    @Value("${erp.rocketmq.topics.order-shipped:${erp.rocketmq.topic-prefix:dev_}order_shipped}")
    private String orderShippedTopic;

    @Value("${erp.rocketmq.topics.order-delivered:${erp.rocketmq.topic-prefix:dev_}order_delivered}")
    private String orderDeliveredTopic;

    @Value("${erp.rocketmq.topics.inventory-updated:${erp.rocketmq.topic-prefix:dev_}inventory_updated}")
    private String inventoryUpdatedTopic;

    /**
     * 发送入库完成事件
     *
     * @param inboundId   入库单ID
     * @param inboundNo   入库单号
     * @param warehouseId 仓库ID
     * @param inboundType 入库类型
     * @param sourceId    来源单据ID
     * @param sourceNo    来源单据编号
     * @param totalQty    总数量
     * @param totalAmount 总金额
     * @param items       入库明细
     */
    public void sendInboundCompleted(Long inboundId, String inboundNo, Long warehouseId, Integer inboundType,
                                     Long sourceId, String sourceNo, BigDecimal totalQty, BigDecimal totalAmount,
                                     List<InboundCompletedEvent.InboundItem> items) {
        InboundCompletedEvent event = InboundCompletedEvent.builder()
                .inboundId(inboundId)
                .inboundNo(inboundNo)
                .warehouseId(warehouseId)
                .inboundType(inboundType)
                .sourceId(sourceId)
                .sourceNo(sourceNo)
                .totalQty(totalQty)
                .totalAmount(totalAmount)
                .items(items)
                .completedAt(LocalDateTime.now())
                .build();

        log.info("发送入库完成事件，inboundNo: {}", inboundNo);
        rocketMQTemplate.syncSend(inboundCompletedTopic, MessageBuilder.withPayload(event).build());
    }

    /**
     * 发送出库完成事件
     *
     * @param outboundId   出库单ID
     * @param outboundNo   出库单号
     * @param warehouseId  仓库ID
     * @param outboundType 出库类型
     * @param orderId      关联订单ID
     * @param orderNo      关联订单编号
     * @param totalQty     总数量
     * @param shippedAt    发货时间
     */
    public void sendOutboundCompleted(Long outboundId, String outboundNo, Long warehouseId, Integer outboundType,
                                      Long orderId, String orderNo, BigDecimal totalQty, LocalDateTime shippedAt) {
        OutboundCompletedEvent event = OutboundCompletedEvent.builder()
                .outboundId(outboundId)
                .outboundNo(outboundNo)
                .warehouseId(warehouseId)
                .outboundType(outboundType)
                .orderId(orderId)
                .orderNo(orderNo)
                .totalQty(totalQty)
                .shippedAt(shippedAt)
                .build();

        log.info("发送出库完成事件，outboundNo: {}", outboundNo);
        rocketMQTemplate.syncSend(outboundCompletedTopic, MessageBuilder.withPayload(event).build());
    }

    /**
     * 发送订单发货事件
     *
     * @param orderId             订单ID
     * @param orderNo             订单编号
     * @param outboundId          出库单ID
     * @param deliveryId          配送单ID
     * @param deliveryNo          配送单号
     * @param deliveryPerson      配送员姓名
     * @param deliveryPhone       配送员电话
     * @param estimatedDeliveryTime 预计送达时间
     * @param shippedAt           发货时间
     */
    public void sendOrderShipped(Long orderId, String orderNo, Long outboundId, Long deliveryId, String deliveryNo,
                                 String deliveryPerson, String deliveryPhone, LocalDateTime estimatedDeliveryTime,
                                 LocalDateTime shippedAt) {
        OrderShippedEvent event = OrderShippedEvent.builder()
                .orderId(orderId)
                .orderNo(orderNo)
                .outboundId(outboundId)
                .deliveryId(deliveryId)
                .deliveryNo(deliveryNo)
                .deliveryPerson(deliveryPerson)
                .deliveryPhone(deliveryPhone)
                .estimatedDeliveryTime(estimatedDeliveryTime)
                .shippedAt(shippedAt)
                .build();

        log.info("发送订单发货事件，orderNo: {}", orderNo);
        rocketMQTemplate.syncSend(orderShippedTopic, MessageBuilder.withPayload(event).build());
    }

    /**
     * 发送订单签收事件
     *
     * @param orderId     订单ID
     * @param orderNo     订单编号
     * @param deliveryId  配送单ID
     * @param deliveryNo  配送单号
     * @param signedQty   签收数量
     * @param signedBy    签收人
     * @param isException 是否异常签收
     * @param signRemark  签收备注
     * @param signedAt    签收时间
     */
    public void sendOrderDelivered(Long orderId, String orderNo, Long deliveryId, String deliveryNo,
                                   BigDecimal signedQty, String signedBy, Boolean isException, String signRemark,
                                   LocalDateTime signedAt) {
        OrderDeliveredEvent event = OrderDeliveredEvent.builder()
                .orderId(orderId)
                .orderNo(orderNo)
                .deliveryId(deliveryId)
                .deliveryNo(deliveryNo)
                .signedQty(signedQty)
                .signedBy(signedBy)
                .isException(isException)
                .signRemark(signRemark)
                .signedAt(signedAt)
                .build();

        log.info("发送订单签收事件，orderNo: {}", orderNo);
        rocketMQTemplate.syncSend(orderDeliveredTopic, MessageBuilder.withPayload(event).build());
    }

    /**
     * 发送库存变更事件
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号
     * @param changeType  变动类型
     * @param changeQty   变动数量
     * @param beforeQty   变动前数量
     * @param afterQty    变动后数量
     * @param sourceType  来源类型
     * @param sourceId    来源单据ID
     */
    public void sendInventoryUpdated(Long warehouseId, Long skuId, String batchNo, Integer changeType,
                                     BigDecimal changeQty, BigDecimal beforeQty, BigDecimal afterQty,
                                     String sourceType, Long sourceId) {
        InventoryUpdatedEvent event = InventoryUpdatedEvent.builder()
                .warehouseId(warehouseId)
                .skuId(skuId)
                .batchNo(batchNo)
                .changeType(changeType)
                .changeQty(changeQty)
                .beforeQty(beforeQty)
                .afterQty(afterQty)
                .sourceType(sourceType)
                .sourceId(sourceId)
                .eventTime(LocalDateTime.now())
                .build();

        log.info("发送库存变更事件，warehouseId: {}, skuId: {}, changeType: {}", warehouseId, skuId, changeType);
        rocketMQTemplate.syncSend(inventoryUpdatedTopic, MessageBuilder.withPayload(event).build());
    }
}
