package com.drstrong.health.assistant.strategy.generateOrder;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author liping
 * @since 2022/1/21
 * 生成工单环境类
 */
@Service
@Slf4j
public class GenerateOrderContext {

    @Autowired
    Map<String, IGenerateOrderStrategy> strategies = new ConcurrentHashMap<>();

    public IGenerateOrderStrategy getStrategy(String eventId) {
        IGenerateOrderStrategy strategy = strategies.get(eventId + "GenerateOrder");
        if (strategy == null) {
            log.error("根据eventId未找到对应的规则{}", eventId);
            return null;
        }
        return strategy;
    }

}
