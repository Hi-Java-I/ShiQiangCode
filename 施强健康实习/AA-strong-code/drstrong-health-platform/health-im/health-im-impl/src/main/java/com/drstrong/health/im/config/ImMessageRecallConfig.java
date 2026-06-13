package com.drstrong.health.im.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/9/29 17:54
 * @ClassName: ImMessageRecallConfig
 * @Description : 读取IM信息撤回的配置
 */
@Deprecated
@Configuration
public class ImMessageRecallConfig {

    /**
     * @see com.drstrong.health.common.enums.AccountTypeEnum (对应的端的数字)
     */

    @Value("${im-message-recall-settings[1]}")
    private String setting1;

    @Value("${im-message-recall-settings[2]}")
    private String setting2;

    @Value("${im-message-recall-settings[3]}")
    private String setting3;

    @Value("${im-message-recall-settings[4]}")
    private String setting4;

    @Bean
    public Map<Integer, String> imMessageRecallSettings() {
        Map<Integer, String> settingsMap = new HashMap<>();
        settingsMap.put(1, setting1);
        settingsMap.put(2, setting2);
        settingsMap.put(3, setting3);
        settingsMap.put(4, setting4);
        return settingsMap;
    }
}
