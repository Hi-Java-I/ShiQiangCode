package com.drstrong.health.assistant.strategy.ai.chatSummery;

import com.drstrong.health.assistant.strategy.smsTemplate.ISmsTemplateStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: xck
 * @Date: 2025/10/14 9:31
 */
@Service
@Slf4j
public class AiChatSummeryContext {

    @Autowired
    Map<String, IAiChatSummeryStrategy> strategies = new ConcurrentHashMap<>();

    public IAiChatSummeryStrategy getStrategy(String eventId) {
        IAiChatSummeryStrategy strategy = strategies.get(eventId + "_" + "chatSummery");
        if (strategy == null) {
            log.error("根据eventId未找到对应的Ai小结的填充规则{}", eventId);
            return null;
        }
        return strategy;
    }

}
