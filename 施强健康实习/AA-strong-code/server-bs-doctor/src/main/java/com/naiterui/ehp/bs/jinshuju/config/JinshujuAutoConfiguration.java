package com.naiterui.ehp.bs.jinshuju.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import com.naiterui.ehp.bs.jinshuju.properties.JinshujuProperties;

/**
 * @author gaoliangliang
 */
@Configuration
@EnableConfigurationProperties(JinshujuProperties.class)
@Import({ JinshujuServiceAutoConfiguration.class })
public class JinshujuAutoConfiguration {
}
