package com.drstrong.health.assistant.strategy.smsTemplate;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: zsy
 * @Date: 2024/10/14 9:31
 */
@Service
@Slf4j
public class SmsTemplateContext {

    @Autowired
    Map<String, ISmsTemplateStrategy> strategies = new ConcurrentHashMap<>();

    public ISmsTemplateStrategy getStrategy(String eventId) {
        ISmsTemplateStrategy strategy = strategies.get(eventId + "Template");
        if (strategy == null) {
            log.error("根据eventId未找到对应的模板的填充规则{}", eventId);
            return null;
        }
        return strategy;
    }

}
