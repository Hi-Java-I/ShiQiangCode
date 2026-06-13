package com.naiterui.ehp.bs.emr.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * MQ 配置类
 *
 * @author liuqiuyi
 * @date 2024/11/15 10:56
 */
@Data
@Configuration
public class MqTopicConfig {

    @Value("${start.disease.course.cycle.topic}")
    private String startDiseaseCourseCycleTopic;

    @Value("${emr.handle.patient.backlog.topic:topId_patient_handle_backlog}")
    private String handlePatientBacklogTopic;
}
