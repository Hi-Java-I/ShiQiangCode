package com.naiterui.ehp.bs.doctor.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

@RefreshScope
@Data
@Configuration
public class NoticePushConfig {

	@Value("${notice.push.topic}")
	private String noticePushTopic;

	@Value("${notice.push.tag}")
	private String noticePushTag;
}
