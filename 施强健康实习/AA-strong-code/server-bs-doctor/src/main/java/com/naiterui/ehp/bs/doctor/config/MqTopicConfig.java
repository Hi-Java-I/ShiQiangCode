package com.naiterui.ehp.bs.doctor.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class MqTopicConfig {

	@Value("${patient.noticeRecord.generate.topic:topId_patient_noticeRecord_generate}")
	private String patientNoticeRecordGenerateTopic;

}
