package com.drstrong.health.cure.config;

import com.drstrong.health.rocket.delay.producer.DelayMqProducer;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author lx
 * @date 2022/1/21 15:45
 */
@Configuration
public class ThirdConfig {
    /**
     * 实现mq自定义延时消息组件
     *
     * @param rocketMQTemplate
     * @return {@link DelayMqProducer}
     * @author lx
     * @date 2022/1/21 16:03
     */
    @Bean
    public DelayMqProducer getDelayMqProducer(RocketMQTemplate rocketMQTemplate){
        return new DelayMqProducer(rocketMQTemplate);
    }
}
