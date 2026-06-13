package com.drstrong.health.user.config.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class MqProperties {

    @Value("${third.party.doctor.register.topic}")
    private String doctorRegisterTopic;

    @Value("${third.party.doctor.register.group}")
    private String doctorRegisterGroup;

    @Value("${user.handle.patient.backlog.topic:topId_patient_handle_backlog}")
    private String handlePatientBacklogTopic;

}
