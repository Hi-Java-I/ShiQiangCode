package com.drstrong.health.cure.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * MQ 的配置类
 *
 * @author liuqiuyi
 * @date 2024/11/15 19:44
 */
@Getter
@Configuration
public class MqTopicConfig {

    @Value("${stop.disease.course.cycle.topic}")
    private String stopDiseaseCourseCycleTopic;

    @Value("${cure.handle.patient.backlog.topic:topId_patient_handle_backlog}")
    private String cureHandlePatientBacklogTopic;


    /**
     * 电话咨询待办失效延迟时间（单位：分，默认24h）
     */
    @Value("${cure.phone.consult.backlog.invalid.delay.time:86400}")
    private Long phoneConsultBacklogInvalidDelayTime;
}
