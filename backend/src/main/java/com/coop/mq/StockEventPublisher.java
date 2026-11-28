package com.coop.mq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 库存事件生产者。
 *
 * 设计要点（面试考点）：
 * 1. 事务提交后才发消息（见 WarehouseOrderServiceImpl），避免事务回滚但消息已发的不一致；
 * 2. 发送失败降级：MQ 故障不影响出入库主流程（生产环境可升级为本地消息表 + 定时重试）。
 */
@Service
public class StockEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(StockEventPublisher.class);

    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    public void publish(StockEvent event) {
        try {
            if (rabbitTemplate == null) {
                log.warn("MQ 未配置，跳过库存事件投递: orderNo={}", event.getOrderNo());
                return;
            }
            rabbitTemplate.convertAndSend(MqConfig.EXCHANGE, MqConfig.ROUTING_KEY, event);
            log.info("库存事件已投递 MQ: orderNo={}, type={}, productId={}",
                    event.getOrderNo(), event.getType(), event.getProductId());
        } catch (Exception e) {
            // 降级：MQ 不可用时只记录日志，保证出入库主流程不受影响
            log.warn("MQ 投递失败，降级忽略: orderNo={}, reason={}", event.getOrderNo(), e.getMessage());
        }
    }
}
