package com.coop.mq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置：Topic 交换机 + 持久化队列 + JSON 消息转换器
 */
@Configuration
public class MqConfig {

    /** 库存事件交换机 */
    public static final String EXCHANGE = "coop.stock.exchange";
    /** 库存预警通知队列 */
    public static final String QUEUE = "stock.notify.queue";
    /** 路由键：出入库完成 */
    public static final String ROUTING_KEY = "stock.completed";

    @Bean
    public TopicExchange stockExchange() {
        // durable=true 交换机持久化，broker 重启不丢
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue stockQueue() {
        // 队列持久化
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding stockBinding(Queue stockQueue, TopicExchange stockExchange) {
        return BindingBuilder.bind(stockQueue).to(stockExchange).with(ROUTING_KEY);
    }

    /** JSON 消息转换器：生产者/消费者统一用 JSON 传输对象 */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
