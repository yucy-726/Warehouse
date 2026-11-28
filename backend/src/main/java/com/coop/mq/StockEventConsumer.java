package com.coop.mq;

import com.coop.mapper.InventoryMapper;
import com.coop.mapper.NotificationMapper;
import com.coop.pojo.Inventory;
import com.coop.pojo.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 库存事件消费者：出入库完成后异步检查低库存并写入预警通知。
 *
 * 设计要点（面试考点）：
 * 1. 业务解耦：单据完成的主流程不再关心预警逻辑，通过 MQ 异步化削峰；
 * 2. 消费幂等/兜底：消费异常只记日志不抛出，防止消息无限重回队列（生产环境接重试队列 + 死信队列）。
 */
@Service
public class StockEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(StockEventConsumer.class);

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @RabbitListener(queues = MqConfig.QUEUE)
    public void onStockEvent(StockEvent event) {
        try {
            log.info("收到库存事件: orderNo={}, type={}, productId={}",
                    event.getOrderNo(), event.getType(), event.getProductId());

            // 异步任务：检查该产品是否触发低库存预警，触发则写系统通知
            List<Inventory> lowStockList = inventoryMapper.findLowStock();
            for (Inventory inv : lowStockList) {
                if (!inv.getProductId().equals(event.getProductId())) {
                    continue;
                }
                Notification notification = new Notification();
                notification.setType("LOW_STOCK");
                notification.setTitle("低库存预警");
                notification.setContent("产品ID " + inv.getProductId() + "（批次 " + inv.getBatchNo()
                        + "）当前库存 " + inv.getQuantity() + " 已低于安全库存，请及时补货");
                notification.setLevel("WARNING");
                notification.setIsRead(0);
                notification.setTargetId(inv.getProductId());
                notification.setCreateTime(new Date());
                notificationMapper.insert(notification);
                log.info("低库存预警通知已生成: productId={}", inv.getProductId());
            }
        } catch (Exception e) {
            // 消费兜底：异常不抛出，避免消息无限重投（生产环境应进重试/死信队列）
            log.error("库存事件消费失败: orderNo={}, reason={}", event.getOrderNo(), e.getMessage());
        }
    }
}
