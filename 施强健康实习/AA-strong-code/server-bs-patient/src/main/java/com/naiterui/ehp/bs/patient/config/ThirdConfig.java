package com.naiterui.ehp.bs.patient.config;

import com.drstrong.health.rocket.delay.producer.DelayMqProducer;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class ThirdConfig {

    @Bean
    public DelayMqProducer getDelayMqProducer(RocketMQTemplate rocketMQTemplate){
        return new DelayMqProducer(rocketMQTemplate);
    }
}
