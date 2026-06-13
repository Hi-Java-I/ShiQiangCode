package com.drstrong.health.im.config;

import com.easemob.im.server.EMProperties;
import com.easemob.im.server.EMService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmServiceConfig {
    @Bean
    public EMService createEMService(EmProperties emProperties) {
        EMProperties properties = EMProperties.builder()
//               该信息为可选，可以不进行设置，Server SDK会自动根据appkey请求到对应的rest服务的baseUri。
//                .setBaseUri(emProperties.getBaseUri())
                .setAppkey(emProperties.getAppkey())
                .setClientId(emProperties.getClientId())
                .setClientSecret(emProperties.getClientSecret())
                .httpConnectionMaxIdleTime(emProperties.getMaxIdleTime())
                // 关闭注册时用户名校验
                .turnOffUserNameValidation()
                .build();
        return new EMService(properties);
    }
}
