package com.drstrong.health.message.config;

import com.drstrong.health.rocket.delay.producer.DelayMqProducer;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;

/**
 * @ClassName: MqDelayConsumerConfig
 * @Author:fant
 * @Description: 创建mq延时队列公共的消费者
 * @Date:Create in 16:41 2022/2/24
 * @version: V1.0
 */
@Configuration
public class MqDelayConsumerConfig {

    @Resource
    private DelayMqProducer delayMqProducer;

}
