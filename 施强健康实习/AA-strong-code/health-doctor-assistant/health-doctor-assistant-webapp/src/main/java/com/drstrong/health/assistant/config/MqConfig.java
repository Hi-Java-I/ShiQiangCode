package com.drstrong.health.assistant.config;

import com.drstrong.health.rocket.delay.producer.DelayMqProducer;
import lombok.Getter;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Getter
@Configuration
public class MqConfig {

    @Value("${work.order.uaa.notification.topic}")
    private String workOrderUaaNotificationTopic;

    @Value("${work.order.uaa.login.tag}")
    private String workOrderUaaLoginTag;

    @Value("${work.order.uaa.logout.tag}")
    private String workOrderUaaLogoutTag;

    @Value("${doctor-assistant.handle.patient.backlog.topic:topId_patient_handle_backlog}")
    private String handledPatientBacklogTopic;

    @Value("${doctor-assistant.patient.efficacyFollowup.backlog.invalid.delay.seconds:604800}")
    private Long patientEfficacyFollowupBacklogInvalidDelaySeconds;

    @Value("${doctor-assistant.patient.efficacyFeedback.backlog.invalid.delay.seconds:604800}")
    private Long patientEfficacyFeedbackBacklogInvalidDelaySeconds;


    @Bean
    public DelayMqProducer getDelayMqProducer(RocketMQTemplate rocketMQTemplate){
        return new DelayMqProducer(rocketMQTemplate);
    }
}
