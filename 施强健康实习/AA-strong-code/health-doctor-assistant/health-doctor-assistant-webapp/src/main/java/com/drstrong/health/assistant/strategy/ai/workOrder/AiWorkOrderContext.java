package com.drstrong.health.assistant.strategy.ai.workOrder;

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
public class AiWorkOrderContext {

    @Autowired
    Map<String, IAiWorkOrderStrategy> strategies = new ConcurrentHashMap<>();

    public IAiWorkOrderStrategy getStrategy(String eventId) {
        IAiWorkOrderStrategy strategy = strategies.get(eventId + "_" + "workOrder");
        if (strategy == null) {
            log.error("根据eventId未找到对应的Ai工单的填充规则{}", eventId);
            return null;
        }
        return strategy;
    }

}
