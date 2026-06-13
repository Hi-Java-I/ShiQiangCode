package com.drstrong.health.sleuth.autoconfigure;

import com.drstrong.health.sleuth.constants.SleuthConstant;
import com.drstrong.health.sleuth.filter.SleuthParamFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/4 11:48
 */

@Configuration
@ConditionalOnProperty(prefix = SleuthConstant.SLEUTH_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
public class SleuthAutoConfiguration {
    @Bean
    public SleuthParamFilter sleuthParamFilter() {
        return new SleuthParamFilter();
    }
}
