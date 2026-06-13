package com.drstrong.health.third.party.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * HIS 对接需要的配置信息
 *
 * @author liuqiuyi
 * @date 2023/2/8 15:36
 */
@Configuration
@Getter
public class HisDataSyncConfig {

	@Value("${his.med.org.id}")
	private String medOrgId;
}
