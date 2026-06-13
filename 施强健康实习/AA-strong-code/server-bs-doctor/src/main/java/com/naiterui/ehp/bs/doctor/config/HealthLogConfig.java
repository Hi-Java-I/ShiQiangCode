package com.naiterui.ehp.bs.doctor.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

@RefreshScope
@Data
@Configuration
public class HealthLogConfig {

	@Value("${doctor.health.log.topic}")
	private String logTopic;

	@Value("${doctor.health.log.tag}")
	private String logTag;
}
